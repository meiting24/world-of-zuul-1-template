package cn.edu.whut.sept.zuul;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 管理游戏可识别的命令词。
 * <p>解析器使用本类判断输入是否合法，游戏使用同一份集合显示可用命令。</p>
 */
public class CommandWords
{
    /** 已注册命令，使用插入顺序便于稳定显示。 */
    private final Set<String> validCommands;

    /** 创建空命令词表；调用方随后注册可用命令。 */
    public CommandWords()
    {
        validCommands = new LinkedHashSet<>();
    }

    /**
     * 将命令词加入可用命令集合。
     *
     * @param commandWord 要注册的非空命令词
     * @throws IllegalArgumentException 命令词为空或仅由空白字符组成时
     */
    public void addCommand(String commandWord)
    {
        if (commandWord == null || commandWord.isBlank()) {
            throw new IllegalArgumentException("Command word must not be blank");
        }
        validCommands.add(commandWord);
    }

    /**
     * 检查给定字符串是否为有效命令词。
     *
     * @param aString 待检查的字符串
     * @return 字符串与某个有效命令相同时返回 {@code true}
     */
    public boolean isCommand(String aString)
    {
        return validCommands.contains(aString);
    }

    /** 将全部有效命令输出到标准输出。 */
    public void showAll()
    {
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
