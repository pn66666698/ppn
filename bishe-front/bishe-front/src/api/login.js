import request from "@/utils/request.js";

export const userLoginService = (data)=>{

    return request.post('/user/login',data)
}

export const userRegisterService = (data)=>{

    return request.post('/user/register',data)
}