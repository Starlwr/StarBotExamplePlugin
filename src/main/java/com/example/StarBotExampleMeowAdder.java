package com.example;

import com.starlwr.bot.core.message.Message;
import com.starlwr.bot.core.message.element.MessageElement;
import com.starlwr.bot.core.message.element.Text;
import com.starlwr.bot.core.plugin.StarBotComponent;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;

import java.util.ArrayList;
import java.util.List;

/**
 * 示例 3：拦截并修改 StarBot 全局默认行为
 * 示例 StarBot 消息推送拦截器
 * 给推送消息中以中文结尾的每一行加上配置中的后缀
 */
@Aspect
@RequiredArgsConstructor // 生成构造函数，供 Spring 注入配置类
@StarBotComponent // 使用该注解将此类注册为 StarBot 组件，会被 StarBot 扫描并注册至 Spring 容器中
public class StarBotExampleMeowAdder {
    /**
     * 示例插件配置类
     */
    private final StarBotExampleProperties properties;

    /**
     * 拦截 StarBot 全局消息发送方法
     */
    @Pointcut("execution(* com.starlwr.bot.core.message.StarBotMessageSender.send(..))")
    public void sendMethod() {}

    @Around("sendMethod()")
    public Object aroundSendMethod(ProceedingJoinPoint joinPoint) throws Throwable {
        // 读取消息后缀，未启用拦截时直接发送原消息
        Object[] args = joinPoint.getArgs();
        String suffix = properties.getMessageSuffix();
        if (!properties.isInterceptMessages() || StringUtils.isEmpty(suffix)) { // 根据配置决定是否添加后缀
            return joinPoint.proceed(args);
        }

        if (args.length > 0 && args[0] instanceof Message message) {
            // 创建一个新列表，存储修改后的消息元素，并记录当前行的末尾字符是否为中文
            List<MessageElement> elements = new ArrayList<>();
            boolean endsWithChinese = false;

            // 循环处理原消息中的每个元素
            for (MessageElement element : message.getElements()) {
                if (!(element instanceof Text text)) {
                    // 保留图片、表情等非文本元素，并重置末尾字符的判断状态
                    elements.add(element);
                    endsWithChinese = false;
                    continue;
                }

                // 逐个字符处理文本，通过换行符判断当前行是否结束
                String value = text.getText();
                StringBuilder updated = new StringBuilder(value.length());
                for (int i = 0; i < value.length(); i++) {
                    char character = value.charAt(i);
                    if (character == '\n' && endsWithChinese) {
                        // 如果当前行以中文结尾，在换行符之前添加后缀
                        updated.append(suffix);
                    }
                    updated.append(character);
                    endsWithChinese = character >= '\u4e00' && character <= '\u9fa5';
                }

                // 将修改后的内容作为文本元素加入列表
                elements.add(new Text(updated.toString()));
            }

            // 如果最后一行以中文结尾，追加后缀
            if (endsWithChinese) {
                elements.add(new Text(suffix));
            }

            // 修改原消息的元素列表
            message.setElements(elements);
        }

        // 继续调用发送方法
        return joinPoint.proceed(args);
    }
}
