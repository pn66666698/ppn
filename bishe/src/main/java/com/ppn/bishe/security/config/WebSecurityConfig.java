package com.ppn.bishe.security.config;


import com.ppn.bishe.security.filter.CustomAuthenticationFilter;
import com.ppn.bishe.security.filter.JwtAuthenticationTokenFilter;
import com.ppn.bishe.security.filter.WebSecurityCorsFilter;
import com.ppn.bishe.security.handler.EntryPointUnauthorizedHandler;
import com.ppn.bishe.security.handler.MyAuthenticationFailureHandler;
import com.ppn.bishe.security.handler.MyAuthenticationSuccessHandler;
import com.ppn.bishe.security.handler.RestAccessDeniedHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.access.channel.ChannelProcessingFilter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import javax.annotation.Resource;

@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
@Configuration
public class WebSecurityConfig extends WebSecurityConfigurerAdapter {
    @Resource
    private UserDetailsService userDetailsService;
    @Autowired
    private JwtAuthenticationTokenFilter jwtAuthenticationTokenFilter;
    @Autowired
    private EntryPointUnauthorizedHandler entryPointUnauthorizedHandler;
    @Autowired
    private RestAccessDeniedHandler restAccessDeniedHandler;
    @Autowired
    private MyAuthenticationSuccessHandler myAuthenticationSuccessHandler;
    @Autowired
    private MyAuthenticationFailureHandler myAuthenticationFailureHandler;

    /**
     * 从容器中取出 AuthenticationManagerBuilder，执行方法里面的逻辑之后，放回容器
     *
     * @param authenticationManagerBuilder
     * @throws Exception
     */
    @Autowired
    public void configureAuthentication(AuthenticationManagerBuilder authenticationManagerBuilder) throws Exception {
        authenticationManagerBuilder.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder());
    }

    //加密
    private PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                // 添加JWT过滤器
                .addFilterBefore(jwtAuthenticationTokenFilter, UsernamePasswordAuthenticationFilter.class)
                // 添加跨域过滤器
                .addFilterBefore(new WebSecurityCorsFilter(), ChannelProcessingFilter.class)
                // 禁用CSRF和会话管理
                .csrf().disable().sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                .authorizeRequests()
                // 允许OPTIONS请求和开放接口
                .antMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .antMatchers("/swagger-ui.html#/**", "/user/register","/user/login","/hotel/queryByPage",
                        "/hotelImage/getCarousel/*","/hotelRoom/page/*","/file/**",
                        "/travelTag/page","/travelTag/list","/tTravelRoute/queryPage","/alipay/**"
                        , "/app/**", "/topic/**", "/queue/**","/websocket/**" ,
                        "/api/location/resolve","/scenic/list","/food/list","food/detail/**"
                        ,"/specialty/list","/tTravelRoute/detail/**","/specialty/detail/**"
                        ,"/hotel/getDetail","/hotel/getHotelFacility/**","/hotelImage/getCarousel/**"
                        ,"/food/detail/**","/scenic/detail/**"
                        // 新增：放行WebSocket路径
                )   // 允许应用目标)
                .permitAll()// 其他请求需要认证
                .anyRequest().authenticated()
                .and()
                .csrf().disable()// 对于WebSocket，通常需要禁用CSRF
                // 配置自定义JSON登录过滤器
                .addFilterAt(customAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class)
                // 配置异常处理
                .exceptionHandling()
                .authenticationEntryPoint(entryPointUnauthorizedHandler)
                .accessDeniedHandler(restAccessDeniedHandler)
                ;
    }

    // 注册自定义JSON登录过滤器
    @Bean
    CustomAuthenticationFilter customAuthenticationFilter() throws Exception {
        CustomAuthenticationFilter filter = new CustomAuthenticationFilter();
        filter.setAuthenticationSuccessHandler(myAuthenticationSuccessHandler);
        filter.setAuthenticationFailureHandler(myAuthenticationFailureHandler);
        filter.setFilterProcessesUrl("/user/login");
        filter.setAuthenticationManager(authenticationManagerBean());
        return filter;
    }

}