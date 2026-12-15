package com.example;

import com.starlwr.bot.core.console.ConsoleCommandContext;
import com.starlwr.bot.core.console.command.StarBotConsoleCommand;
import com.starlwr.bot.core.plugin.StarBotComponent;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import java.util.List;

/**
 * 示例 5：注册 StarBot 终端命令
 * 示例 StarBot 终端命令
 * 该命令会在终端接收到 “hello” 或 “hi” 时触发，并回复配置中的问候语
 * 该示例仅重写了 StarBotConsoleCommand 接口的部分方法，命令用法使用接口默认实现，可通过重写对应方法自定义命令行为
 */
@StarBotComponent // 使用该注解将此类注册为 StarBot 组件，会被 StarBot 扫描并注册至 Spring 容器中
@RequiredArgsConstructor(onConstructor_ = @Autowired) // 生成构造函数，供 Spring 注入配置类
@ConditionalOnProperty(name = "starbot.example.console-hello-enabled", havingValue = "true", matchIfMissing = true) // 根据配置决定是否注册终端命令
public class HelloConsoleCommand implements StarBotConsoleCommand { // 实现 StarBotConsoleCommand 接口，即可被 StarBot 自动注册为终端命令
    /**
     * 示例插件配置类
     */
    private final StarBotExampleProperties properties;

    /**
     * 命令唯一标识，如不重写此方法，默认为实现类的全路径类名
     */
    @Override
    public String getId() {
        return "starbot.example.console.hello"; // 通过重写方法，可以自定义命令 ID，要求唯一
    }

    /**
     * 命令名称，作为终端命令的触发词
     */
    @Override
    public String getName() {
        return "hello";
    }

    /**
     * 命令别名，也可作为终端命令的触发词，如不重写此方法默认无别名
     */
    @Override
    public List<String> getAliases() {
        return List.of("hi"); // 通过重写方法，可以自定义多个命令别名
    }

    /**
     * 命令简介
     */
    @Override
    public String getDescription() {
        return "在终端向你问好";
    }

    /**
     * 命令所需参数个数，参数由终端解析，非负数表示由 StarBot 统一检查参数个数，数量不符时不会触发命令，如不重写此方法，默认 -1 表示不限制，由命令自行处理
     */
    @Override
    public int getArgumentCount() {
        return 0; // 此命令不需要参数，“hello 1” 或 “hi 1” 会提示命令用法
    }

    /**
     * 触发命令后命令执行的方法
     * @param context 命令上下文
     */
    @Override
    public void execute(ConsoleCommandContext context) {
        context.reply(properties.getConsoleGreeting());
    }
}
