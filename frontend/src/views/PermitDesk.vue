<!-- Copyright 2026 上海如静知华信息科技有限公司 · https://www.zhuatech.cn/ -->
<script setup>
import {computed,onMounted,ref,reactive} from 'vue'
import http from '../api/http'
import AppShell from '../components/AppShell.vue'
import {statusLabel,actionLabel,verbs,reasons,localTime,code} from '../api/permits.mjs'
import '../assets/permit.css'
const props=defineProps({mode:{type:String,required:true}})
const root='/agentsec/permits'
const filters=reactive({q:'',status:'ALL'})
const sheet=ref({items:[],count:0,page:1}),panel=ref(),drawer=ref(null),info=ref(null)
const form=reactive({}),call=reactive({}),task=ref(''),note=ref(''),locked=ref(false)
const message=ref(''),warning=ref(''),notice=ref(''),result=ref(null)
const ticket=computed(()=>info.value?.ticket)
const item=computed(()=>ticket.value?.permit)
const buttons=computed(()=>ticket.value?.allowed||[])
const title=computed(()=>drawer.value==='apply'?'新增授权申请':item.value?.externalNo||'授权详情')
const fields=[['agent','Agent 编号',50],['toolKey','工具编码',64],['releaseTag','工具版本',40],['resource','目标资源编码',120]]
let queryNo=0

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
async function load(page=1){
  const request=++queryNo
  warning.value=''
  try{
    const {data}=await http.get(root,{params:{...filters,page}})
    if(request!==queryNo)return
    if(!data.success)throw Error(data.message)
    if(!data.data.items.length&&page>1)return load(page-1)
    sheet.value=data.data
  }catch(e){
    if(request!==queryNo)return
    sheet.value={items:[],page:1,count:0}
    warning.value=e.response?.data?.message||e.message
  }
}
/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
function formReset(){
  task.value=note.value=message.value=''
  result.value=null
  locked.value=false
}
/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
function present(){
  notice.value=''
  if(!panel.value.open)panel.value.showModal()
}
/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
function create(){
  formReset();drawer.value='apply'
  info.value=null
  Object.assign(form,{externalNo:code(),agent:'',toolKey:'',releaseTag:'',resource:'',operation:'READ',quota:1,minutes:30,justification:''})
  present()
}
/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
function prepare(op){
  formReset()
  task.value=op
  if(op==='CHECK'){
    Object.assign(call,{sequenceNo:code(),operation:item.value.operation})
    for(const [key] of fields)call[key]=item.value[key]
  }
}
/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
async function read(id,page=1){
  notice.value=''
  const {data}=await http.get(root+'/'+id,{params:{page}})
  if(!data.success)throw Error(data.message)
  info.value=data.data
}
/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
async function open(id,page=1){
  if(busy.value)return
  formReset()
  busy.value=true
  drawer.value='detail'
  info.value=null
  present()
  try{await read(id,page)}
  catch(e){message.value=e.response?.data?.message||e.message}
  finally{busy.value=false}
}
const busy=ref(false)
/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
async function save(){
  if(busy.value||locked.value)return
  message.value=notice.value=''
  const add=drawer.value==='apply'
  const check=task.value==='CHECK'
  const path=add?'':'/'+item.value.id+(check?'/check':'/review')
  const payload=add?{...form}:check?{...call}:{action:task.value,note:note.value,version:item.value.revision}
  busy.value=true
  try{
    const {data}=await http.post(root+path,payload)
    if(!data.success)throw Error(data.message)
    const record=data.data
    if(check)result.value=record
    task.value=''
    if(add){
      drawer.value='detail'
      filters.q='';filters.status='ALL'
    }
    const id=check?item.value.id:record.permit.id
    locked.value=true
    await read(id)
    notice.value=add?'已登记':check?'':actionLabel[payload.action]+'成功'
    locked.value=false
    await load(add?1:sheet.value.page)
  }catch(e){
    const status=e.response?.status
    if(!status||status>=500||[403,404,409].includes(status))locked.value=true
    message.value=e.response?.data?.message||'响应中断，先刷新并核对审批记录。'
  }finally{busy.value=false}
}
function closePanel(){if(!busy.value)panel.value.close()}
onMounted(()=>load())
</script>
<template>
  <AppShell :mode="props.mode">
    <div class="gate-desk">
      <div class="pg-bar"><h1>工具授权单</h1><small>{{sheet.actor}}　{{sheet.reviewer?'复核人员':'申请人'}}</small>
        <button :disabled="busy" @click="load(sheet.page)">刷新</button>
        <button class="pg-blue" @click="create">新增申请</button></div>
      <p v-if="warning" role="alert">{{warning}}</p>
      <section>
        <form class="pg-bar" @submit.prevent="load()">
          <input v-model.trim="filters.q" type="search" placeholder="申请号、工具、资源或申请人" aria-label="检索授权" maxlength="110">
          <select aria-label="授权状态" v-model="filters.status" @change="load()">
            <option v-for="(v,k) in statusLabel" :key="k" :value="k">{{v}}</option>
          </select>
          <button type="submit">查询</button>
          <button type="button" @click="filters.status='ALL';filters.q='';load()">清空</button>
        </form>
        <div class="pg-table">
          <table>
            <thead><tr><th>申请编号</th><th>申请人</th><th>Agent</th><th>工具 / 版本</th><th>资源</th><th>动作</th>
              <th>已用 / 配额</th><th>过期时间（上海）</th><th>状态</th><th>操作</th></tr></thead>
            <tbody>
              <tr v-for="{permit:r,status} in sheet.items" :key="r.id">
                <td><button class="pg-link" @click="open(r.id)">{{r.externalNo}}</button></td>
                <td>{{r.applicant}}</td><td>{{r.agent}}</td><td>{{r.toolKey}} / {{r.releaseTag}}</td><td>{{r.resource}}</td>
                <td>{{verbs[r.operation]}}</td><td>{{r.consumed}} / {{r.quota}}</td><td>{{localTime(r.expiresAt)}}</td>
                <td><span :class="'pg-'+status">{{statusLabel[status]||status}}</span></td>
                <td><button class="pg-link" @click="open(r.id)">查看 / 处理</button></td>
              </tr>
              <tr v-if="!sheet.items.length"><td colspan="10">{{warning?'加载失败':'无符合条件的授权'}}</td></tr>
            </tbody>
          </table>
        </div>
        <div class="pg-bar pg-end">共 {{sheet.count}} 条　第 {{sheet.page}} 页
          <button @click="load(sheet.page-1)" :disabled="sheet.page<=1">上一页</button>
          <button @click="load(sheet.page+1)" :disabled="sheet.page*20>=sheet.count">下一页</button>
        </div>
      </section>
      <dialog ref="panel" aria-labelledby="permit-title" @cancel="busy&&$event.preventDefault()">
        <div class="pg-bar"><h2 id="permit-title">{{title}}</h2><button @click="closePanel" :disabled="busy">关闭</button></div>
        <p v-if="message" role="alert">{{message}}</p>
        <p v-if="notice" role="status">{{notice}}</p>
        <form v-if="drawer==='apply'" @submit.prevent="save">
          <fieldset :disabled="busy||locked">
            <label class="full">关联编号<input v-model.trim="form.externalNo" required maxlength="64"></label>
            <label v-for="[k,text,max] in fields" :key="k">{{text}}
              <input v-model.trim="form[k]" :maxlength="max" required pattern="[A-Za-z0-9](?:[A-Za-z0-9._:]|-)*" placeholder="英文、数字、点、横线、冒号"></label>
            <label>申请操作<select v-model="form.operation" @change="form.quota=1;form.minutes=Math.min(form.minutes,60)">
              <option v-for="(name,key) in verbs" :key="key" :value="key">{{name}}</option>
            </select></label>
            <label>最大调用次数<input type="number" v-model.number="form.quota" required min="1" :max="form.operation==='READ'?50:1"></label>
            <label>有效分钟（自申请时起）<input type="number" v-model.number="form.minutes" required min="1" :max="form.operation==='READ'?1440:60"></label>
            <label class="full">用途及审批依据<input v-model.trim="form.justification" maxlength="200" required></label>
            <button class="pg-blue">提交申请</button>
          </fieldset>
        </form>
        <template v-else-if="item">
          <h3>{{item.agent}}　/　{{item.toolKey}}　·　{{item.releaseTag}}</h3>
          <dl>
            <dt>申请账号</dt><dd>{{item.applicant}}</dd>
            <dt>状态</dt><dd>{{statusLabel[ticket.status]}}</dd>
            <dt>资源</dt><dd>{{item.resource}}</dd><dt>操作</dt><dd>{{verbs[item.operation]}}</dd>
            <dt>申请时间</dt><dd>{{localTime(item.submittedAt)}}</dd>
            <dt>截止时间</dt><dd>{{localTime(item.expiresAt)}}</dd>
            <dt>已用 / 配额</dt><dd>{{item.consumed}} / {{item.quota}}</dd><dt>修订号</dt><dd>{{item.revision}}</dd>
            <dt>用途</dt><dd class="full">{{item.justification}}</dd>
          </dl>
          <p v-if="result" role="status">{{result.decision==='ALLOW'?'本次允许':'本次拒绝'}}　{{reasons[result.reason]||result.reason}} · 剩余 {{result.remaining}} 次</p>
          <div class="pg-bar" v-if="!locked">
            <button v-for="b in buttons" :key="b" :class="{'pg-blue':task===b}" :disabled="busy" @click="prepare(b)">{{actionLabel[b]}}</button>
          </div>
          <form v-if="task" @submit.prevent="save">
            <fieldset :disabled="busy||locked">
              <template v-if="task==='CHECK'">
                <label class="full">核验流水号 <input v-model.trim="call.sequenceNo" required maxlength="64"></label>
                <label v-for="[code,caption,n] in fields" :key="code">{{caption}}<input required v-model.trim="call[code]" :maxlength="n"></label>
                <label>本次动作<select v-model="call.operation"><option v-for="(v,k) in verbs" :key="k" :value="k">{{v}}</option></select></label>
                <p class="full">请填写调用方实际版本，核验通过即扣减次数。本页面不执行外部工具。</p>
              </template>
              <label class="full" v-else>{{actionLabel[task]}}原因<input v-model.trim="note" required maxlength="200"></label>
              <button :disabled="task!=='CHECK'&&!note" class="pg-blue">确认{{actionLabel[task]}}</button>
            </fieldset>
          </form>
          <h3>审批与核验记录</h3>
          <div class="pg-table"><table>
            <thead><tr><th>处理时间</th><th>经办</th><th>操作</th><th>结果</th><th>剩余</th><th>说明与调用范围</th></tr></thead>
            <tbody><tr v-for="event in info.history" :key="event.id">
              <td>{{localTime(event.loggedAt)}}</td><td>{{event.actor}}</td><td>{{actionLabel[event.action]||event.action}}</td>
              <td>{{statusLabel[event.outcome]||({ALLOW:'允许',DENY:'拒绝'}[event.outcome])}}</td><td>{{event.remaining}}</td>
              <td>{{reasons[event.message]||event.message}}<small v-if="event.sequenceNo">{{event.sequenceNo}} · {{event.callScope}}</small></td>
            </tr></tbody>
          </table></div>
          <div class="pg-bar pg-end">记录 {{info.count}} 条　第 {{info.page}} 页
            <button :disabled="busy||info.page<=1" @click="open(item.id,info.page-1)">上页</button>
            <button :disabled="busy||info.page*20>=info.count" @click="open(item.id,info.page+1)">下页</button>
          </div>
        </template>
        <p v-if="busy" aria-live="polite">处理中…</p>
        <button v-if="locked" :disabled="busy" @click="panel.close();load(sheet.page)">关闭并刷新台账</button>
      </dialog>
    </div>
  </AppShell>
</template>
