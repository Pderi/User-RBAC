package com.rbac;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 用户权限管理系统启动类
 * 
 * @author System
 * @since 2024-01-01
 */
@SpringBootApplication
@MapperScan("com.rbac.mapper")
public class RbacApplication {

  public static void main(String[] args) {
    SpringApplication.run(RbacApplication.class, args);
    System.out.println("=================================");
    System.out.println("用户权限管理系统启动成功！");
    System.out.println("访问地址: http://localhost:8080");
    System.out.println("=================================");
  }
}
