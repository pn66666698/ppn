import { createRouter, createWebHashHistory } from 'vue-router'





// 登录/注册
import Login from '@/components/login/LoginHome.vue'
import RegisterPage from "@/components/login/RegisterPage.vue";
import UserHomePage from "@/components/user/UserHomePage.vue";
import Mine from "@/components/user/Mine.vue";
import TravelList from "@/components/user/TravelList.vue";
import HotelList from "@/components/user/hotel/HotelList.vue";
import FoodList from "@/components/user/food/FoodList.vue";
import SpecialList from "@/components/user/specialty/SpecialList.vue";
import ScenicList from "@/components/user/scenic/ScenicList.vue";
import HotelDetail from "@/components/user/hotel/HotelDetail.vue";
import HotelFacility from "@/components/user/hotel/HotelFacility.vue";
import SpecialtyDetail from "@/components/user/specialty/SpecialtyDetail.vue";
import FoodDetail from "@/components/user/food/FoodDetail.vue";
import ScenicDetail from "@/components/user/scenic/ScenicDetail.vue";
import AdminHome from "@/components/admin/AdminHome.vue";
import AdminSpecialty from "@/components/admin/AdminSpecialty.vue";
import AdminFood from "@/components/admin/AdminFood.vue";
import AdminTag from "@/components/admin/AdminTag.vue";
import AdminHotel from "@/components/admin/AdminHotel.vue";
import AdminTravelRoute from "@/components/admin/AdminTravelRoute.vue";
import HotelMerchantPage from "@/components/hotel/HotelMerchantPage.vue";
import AdminScenicSpot from "@/components/admin/AdminScenicSpot.vue";
import Hotel from "@/components/hotel/Hotel.vue";
import Order from "@/components/hotel/Order.vue";
import AdminCustom from "@/components/admin/AdminCustom.vue";
import AdminHotelOrder from "@/components/admin/AdminHotelOrder.vue";
import AdminTravelOrder from "@/components/admin/AdminTravelOrder.vue";
import TravelMerchantHome from "@/components/travel/TravelMerchantHome.vue";
import TravelMerchantList from "@/components/travel/TravelMerchantList.vue";
import TravelMerchantOrder from "@/components/travel/TravelMerchantOrder.vue";
import CustomRequire from "@/components/user/require/CustomRequire.vue";
import HotelToPayOrder from "@/components/user/hotelOrder/HotelToPayOrder.vue";
import HotelOrderPaid from "@/components/user/hotelOrder/HotelOrderPaid.vue";
import HotelOrderAll from "@/components/user/hotelOrder/HotelOrderAll.vue";
import TravelOrderToPay from "@/components/user/travelOrder/TravelOrderToPay.vue";
import TravelOrderPaid from "@/components/user/travelOrder/TravelOrderPaid.vue";
import TravelOrderAll from "@/components/user/travelOrder/TravelOrderAll.vue";
import TravelDetail from "@/components/user/TravelDetail.vue";
import Chat from "@/components/user/Chat.vue";
import AdminChat from "@/components/admin/AdminChat.vue";
import AdminChatDetail from "@/components/admin/AdminChatDetail.vue";
import Profile from "@/components/user/Profile.vue";
import AdminCustomDetail from "@/components/admin/AdminCustomDetail.vue";
import AdminVuew from "@/components/admin/AdminVuew.vue";


const routes = [

    { path: '/', redirect: '/home' }, // 默认跳首页
    {
        path: '/home',
        component: UserHomePage,
        redirect: '/home/travel',
        children: [

            { path: 'travel', component: TravelList, name: 'Travel' },
            {path:'travel/detail/:id',component: TravelDetail, name: 'TravelDetail'},
            { path: 'hotel', component: HotelList, name: 'Hotel' },
            { path: 'scenic', component: ScenicList, name: 'Scenic' },
            { path: 'scenic/detail/:id',
                component: ScenicDetail,
                name: 'ScenicDetail'},
            { path: 'food', component: FoodList, name: 'Food' },
            {
                path: 'food/detail/:id',
                component: FoodDetail,
                name: 'FoodDetail'
            },
            { path: 'special', component: SpecialList, name: 'Special' },
            {path:'hotel/detail/:id' ,component: HotelDetail, name: 'HotelDetail'},
            {
                path: 'hotel/facility/:id', // 动态路由：接收酒店ID
                component: HotelFacility,
                name: 'HotelFacility'
            },
            {
                path:'SpecialtyDetail/:id',
                component: SpecialtyDetail,
                name: 'SpecialtyDetail'
            }
        ]
    },
    {path:'/admin' , component: AdminHome, name: 'Admin' , redirect: '/admin/user',
        children: [
            { path: 'user', component: () => import('@/components/admin/AdminUser.vue'), name: 'AdminUser' },
            {path:'specialty' ,component: AdminSpecialty,name :'AdminSpecialty'},
            {path: 'food' , component:AdminFood ,name:'AdminFood'},
            {path:'tag' ,component: AdminTag,name:'AdminTag'},
            {path:'hotel' ,component: AdminHotel,name:'AdminHotel'},
            {path:'travel' ,component: AdminTravelRoute,name:'AdminTravelRoute'},
            {path:'spot' , component: AdminScenicSpot , name :'AdminScenicSpot'},
            {path:'custom',component: AdminCustom,name:'AdminCustom'},
            {path: 'custom/detail:id',component: AdminCustomDetail,name:'AdminCustomDetail'},
            {path:'hotelOrder',component: AdminHotelOrder,name:'AdminHotelOrder'},
            {path:'travelOrder',component: AdminTravelOrder,name:'AdminTravelOrder'},
            {path:'chat',component: AdminChat,name:'AdminChat'},
            {path:'chat/history:id',component: AdminChatDetail,name:'AdminChatDetail'},
            {path:'view',component: AdminVuew,name: 'AdminVuew'}
        ]
    },
    {path:'/hotelMerchant' ,component: HotelMerchantPage,name:'HotelMerchant',redirect:'/hotelMerchant/hotel',
    children: [
        {path:'hotel',component:Hotel,name:'HotelA'},
        {path:'order',component:Order , name: 'Order'}
    ]},
    {path:'/travelMerchant' ,component: TravelMerchantHome,name:'TravelMerchant',
        redirect: '/travelMerchant/travel',
    children: [
        {path: 'travel',component: TravelMerchantList,name:'TravelMerchantList'},
        {path:'order',component: TravelMerchantOrder,name:'TravelMerchantOrder'}
    ]},
    { path: '/custom', component: CustomRequire, name: 'CustomRequire'},
    { path: '/mine', component: Mine, name: 'Mine'},
    {path:'/orderToPay' ,component: HotelToPayOrder,name: 'HotelToPayOrder'},
    {path:'/orderPaid',component: HotelOrderPaid,name:'HotelOrderPaid'},
    {path:'/orderAll',component: HotelOrderAll,name:'HotelOrderAll'},
    {path:'/travelToPay',component: TravelOrderToPay,name:'TravelOrderToPay'},
    {path: '/travelPaid',component: TravelOrderPaid,name:'TravelOrderPaid'},
    {path:'/travelAll',component: TravelOrderAll,name:'TravelOrderAll'},
    {path:'/user/chat',component: Chat,name:'UserChat'},

    {path:'/user/profile',component: Profile,name:'Profile'},

    // 10. 登录/注册（独立页面，无导航栏）
    { path: '/login', name: 'Login', component: Login },
    {path:'/register' , name : 'Register', component: RegisterPage}


]

const router = createRouter({
    history: createWebHashHistory(),
    routes,
})

export default router
