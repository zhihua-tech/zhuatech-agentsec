/* Copyright 2026 上海如静知华信息科技有限公司 · https://www.zhuatech.cn/ */
export const statusLabel={ALL:'全部状态',PENDING:'待审批',ACTIVE:'生效中',DECLINED:'已拒绝',CANCELLED:'已撤回',REVOKED:'已撤销',EXPIRED:'已过期',EXHAUSTED:'次数用尽'}
export const actionLabel={APPLY:'申请',APPROVE:'批准',DECLINE:'拒绝',REVOKE:'撤销',CANCEL:'撤回',CHECK:'核验'}
export const verbs={READ:'读取',WRITE:'写入',REMOVE:'删除'}
export const reasons={...statusLabel,APPROVED_SCOPE:'已按审批范围核验',REPLAY:'重复流水，不得再次执行',VERSION_MISMATCH:'版本不一致',AGENT_MISMATCH:'Agent 不一致',TOOL_MISMATCH:'工具不一致',ACTION_MISMATCH:'操作不一致',RESOURCE_MISMATCH:'资源不一致',POLICY_DENIED:'范围规则拒绝'}

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
export function localTime(iso){
  return new Intl.DateTimeFormat('sv-SE',{dateStyle:'short',timeStyle:'medium',timeZone:'Asia/Shanghai'}).format(new Date(iso))
}

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
export function code(){
  return 'CHK-'+Array.from(crypto.getRandomValues(new Uint8Array(12)),v=>v.toString(16).padStart(2,'0')).join('').toUpperCase()
}
