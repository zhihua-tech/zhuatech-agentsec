/* Copyright 2026 上海如静知华信息科技有限公司 · https://www.zhuatech.cn/ */
import {createRouter,createWebHistory} from 'vue-router';import LoginView from '../views/LoginView.vue';import ShopfloorDashboard from '../views/shopfloor/ShopfloorDashboard.vue';import OperationReport from '../views/shopfloor/OperationReport.vue';import AdminDashboard from '../views/admin/AdminDashboard.vue';import WorkOrderList from '../views/admin/WorkOrderList.vue';import ModulePage from '../views/ModulePage.vue'
import PermitDesk from '../views/PermitDesk.vue'
const routes=[
 {path:'/shopfloor/permits',component:PermitDesk,props:{mode:'shopfloor'}},
 {path:'/admin/permits',component:PermitDesk,props:{mode:'admin'}},
 {path:'/',redirect:'/login'},{path:'/login',component:LoginView},{path:'/shopfloor',component:ShopfloorDashboard},{path:'/shopfloor/report',component:OperationReport},{path:'/shopfloor/:module',component:ModulePage,props:r=>({mode:'shopfloor',module:r.params.module})},{path:'/admin',component:AdminDashboard},{path:'/admin/work-orders',component:WorkOrderList},{path:'/admin/:module',component:ModulePage,props:r=>({mode:'admin',module:r.params.module})}]
const router=createRouter({history:createWebHistory(),routes});router.beforeEach(to=>{if(to.path==='/login')return true;if(!localStorage.getItem('zhuatech-agentsec-user')&&import.meta.env.VITE_DEMO_MODE!=='true')return '/login';return true});export default router
