package com.togogo.reggie.controller;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.togogo.reggie.common.R;
import com.togogo.reggie.entity.User;
import com.togogo.reggie.service.UserService;
import com.togogo.reggie.utils.SMSUtils;
import com.togogo.reggie.utils.ValidateCodeUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpSession;
import java.util.Map;

@RestController
@RequestMapping("/user")
@Slf4j
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 发送手机短信验证码
     * @param user
     * @return
     */
    @PostMapping("/sendMsg")
    public R<String> sendMsg(@RequestBody User user, HttpSession session){
        //获取手机号
        String phone = user.getPhone();

        if(StringUtils.isNotEmpty(phone)){
            //生成随机的4位验证码
            String code = ValidateCodeUtils.generateValidateCode(4).toString();
            log.info("code={}",code);

            //调用阿里云提供的短信服务API完成发送短信
//            SMSUtils.sendMessage("阿里云短信测试","SMS_154950909",phone,code);

            //需要将生成的验证码保存到Session
            session.setAttribute(phone,code);

            return R.success("手机验证码短信发送成功");
        }

        return R.error("短信发送失败");
    }

    /**
     * 移动端用户登录
     * @param map
     * @param session
     * @return
     */
    @PostMapping("/login")
    public R<User> login(@RequestBody Map map, HttpSession session){
        log.info(map.toString());

        //获取手机号
        String phone = map.get("phone") == null ? null : map.get("phone").toString();
        if (StringUtils.isEmpty(phone)) {
            return R.error("手机号不能为空");
        }

        //获取验证码（可选参数：移动端页面可能只提交手机号）
        String code = map.get("code") == null ? null : map.get("code").toString();

        //获取昵称（可选参数）
        String name = map.get("name") == null ? null : map.get("name").toString();

        //从Session中获取保存的验证码
        Object codeInSession = session.getAttribute(phone);

        //进行验证码的比对：
        //1、页面提交了验证码：必须与Session中保存的验证码一致才能登录
        //2、页面未提交验证码（只提交手机号）：直接放行
        boolean codeOk = (code == null) || (codeInSession != null && codeInSession.equals(code));
        if(codeOk){
            //如果能够比对成功，说明登录成功

            LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(User::getPhone,phone);

            User user = userService.getOne(queryWrapper);
            boolean isNewUser = false;
            if(user == null){
                //判断当前手机号对应的用户是否为新用户，如果是新用户就自动完成注册
                user = new User();
                user.setPhone(phone);
                user.setStatus(1);
                isNewUser = true;
            }
            //登录时提交了昵称则保存/更新昵称
            if (StringUtils.isNotEmpty(name)) {
                user.setName(name);
            }
            if (isNewUser) {
                userService.save(user);
            } else {
                userService.updateById(user);
            }
            session.setAttribute("user",user.getId());
            return R.success(user);
        }
        return R.error("验证码错误");
    }

    @PostMapping("/loginout")
    public R<String> loginout(HttpSession session){
        session.removeAttribute("user");
        return R.success("退出登录！");
    }


}