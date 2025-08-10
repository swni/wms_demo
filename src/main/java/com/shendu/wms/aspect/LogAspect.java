package com.shendu.wms.aspect;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shendu.wms.common.OperationResult;
import com.shendu.wms.common.OperationType;
import com.shendu.wms.entity.OperationLog;
import com.shendu.wms.service.OperationLogService;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Arrays;

/**
 * 日志记录AOP切面，用于自动记录系统操作日志
 */
//@Aspect
//@Component
public class LogAspect {

    private final OperationLogService operationLogService;
    private final ObjectMapper objectMapper;

    public LogAspect(OperationLogService operationLogService, ObjectMapper objectMapper) {
        this.operationLogService = operationLogService;
        this.objectMapper = objectMapper;
    }

    /**
     * 定义切点：拦截所有Service层的增删改方法
     */
    @Pointcut("execution(* com.shendu.wms.service.impl.*ServiceImpl.save*(..)) || " +
            "execution(* com.shendu.wms.service.impl.*ServiceImpl.insert*(..)) || " +
            "execution(* com.shendu.wms.service.impl.*ServiceImpl.update*(..)) || " +
            "execution(* com.shendu.wms.service.impl.*ServiceImpl.delete*(..)) || " +
            "execution(* com.shendu.wms.service.impl.*ServiceImpl.processInbound*(..)) || " +
            "execution(* com.shendu.wms.service.impl.*ServiceImpl.batch*(..))")
    public void operationPointcut() {}

    /**
     * 方法执行成功后记录日志
     */
    @AfterReturning(pointcut = "operationPointcut()", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        try {
            OperationLog log = buildOperationLog(joinPoint);
            log.setResult(OperationResult.SUCCESS.getCode());

            // 处理方法参数和结果，提取变更前后的数据
            handleOperationData(joinPoint, result, log);

            operationLogService.saveOperationLog(log);
        } catch (Exception e) {
            // 记录日志本身的异常，但不影响主业务
            e.printStackTrace();
        }
    }

    /**
     * 方法抛出异常时记录日志
     */
    @AfterThrowing(pointcut = "operationPointcut()", throwing = "ex")
    public void logAfterThrowing(JoinPoint joinPoint, Exception ex) {
        try {
            OperationLog log = buildOperationLog(joinPoint);
            log.setResult(OperationResult.FAIL.getCode());
            log.setErrorMsg(ex.getMessage() != null ? ex.getMessage() : ex.getClass().getName());

            operationLogService.saveOperationLog(log);
        } catch (Exception e) {
            // 记录日志本身的异常，但不影响主业务
            e.printStackTrace();
        }
    }

    /**
     * 构建基础的操作日志信息
     */
    private OperationLog buildOperationLog(JoinPoint joinPoint) {
        OperationLog log = new OperationLog();

        // 设置操作时间
        log.setOperationTime(LocalDateTime.now());

        // 获取当前请求信息
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            log.setIpAddress(request.getRemoteAddr());
            log.setOperationUrl(request.getRequestURI());
        }

        // 获取方法和类信息
        String className = joinPoint.getTarget().getClass().getSimpleName();
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        String methodName = method.getName();

        // 设置模块名称（去除ServiceImpl后缀）
        log.setModule(className.replace("ServiceImpl", ""));

        // 解析操作类型
        determineOperationType(methodName, log);

        // 设置操作人信息（实际项目中应从上下文获取当前登录用户）
        // 这里使用默认值，实际应用中需要替换为真实的用户信息获取逻辑
        log.setOperatorId(1);
        log.setOperatorName("system");

        // 记录请求参数
        try {
            log.setRequestParams(objectMapper.writeValueAsString(joinPoint.getArgs()));
        } catch (JsonProcessingException e) {
            log.setRequestParams(Arrays.toString(joinPoint.getArgs()));
        }

        return log;
    }

    /**
     * 确定操作类型
     */
    private void determineOperationType(String methodName, OperationLog log) {
        if (methodName.startsWith("save") || methodName.startsWith("insert") || methodName.startsWith("add") || methodName.startsWith("processInbound")) {
            log.setOperationType(OperationType.ADD.getCode());
            log.setDescription(OperationType.ADD.getDescription() + "数据");
        } else if (methodName.startsWith("update")) {
            log.setOperationType(OperationType.UPDATE.getCode());
            log.setDescription(OperationType.UPDATE.getDescription() + "数据");
        } else if (methodName.startsWith("delete") || methodName.startsWith("remove")) {
            log.setOperationType(OperationType.DELETE.getCode());
            log.setDescription(OperationType.DELETE.getDescription() + "数据");
        } else if (methodName.startsWith("batch")) {
            log.setOperationType(OperationType.BATCH.getCode());
            log.setDescription(OperationType.BATCH.getDescription() + "处理数据");
        }
    }

    /**
     * 处理操作数据，提取变更前后的信息
     */
    private void handleOperationData(JoinPoint joinPoint, Object result, OperationLog log) {
        try {
            String methodName = joinPoint.getSignature().getName();
            Object[] args = joinPoint.getArgs();

            // 处理更新操作
            if (methodName.startsWith("update")) {
                if (args != null && args.length > 0) {
                    // 记录更新后的数据
                    log.setAfterData(objectMapper.writeValueAsString(args[0]));

                    // TODO: 如果需要记录更新前的数据，需要在这里查询原始数据
                    // log.setBeforeData(...);
                }
            }
            // 处理新增操作
            else if (methodName.startsWith("save") || methodName.startsWith("insert") || methodName.startsWith("add")) {
                if (args != null && args.length > 0) {
                    // 记录新增的数据
                    log.setAfterData(objectMapper.writeValueAsString(args[0]));
                }
            }
            // 处理删除操作
            else if (methodName.startsWith("delete")) {
                // 记录删除的条件或ID
                log.setBeforeData(objectMapper.writeValueAsString(args));
            }
        } catch (Exception e) {
            log.setErrorMsg("解析操作数据失败: " + e.getMessage());
        }
    }
}
