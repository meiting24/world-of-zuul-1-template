package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 读取并解析玩家输入的文本命令。
 * <p>本类将第一和第二个单词封装为 {@link Command}，并使用
 * {@link CommandWords} 校验命令词。</p>
 */
public class Parser
{
    /** 用于检查有效命令词并显示命令列表。 */
    private CommandWords commands;
    /** 从标准输入读取玩家输入。 */
    private Scanner reader;

    /** 创建解析器，并初始化命令表和标准输入读取器。 */
    public Parser()
    {
        this(createDefaultCommands());
    }

    /**
     * 创建解析器并使用给定的命令词集合。
     *
     * @param commands 游戏注册的命令词集合
     */
    public Parser(CommandWords commands)
    {
        this.commands = commands;
        reader = new Scanner(System.in);
    }

    /**
     * 创建与原版一致的默认命令词集合。
     *
     * @return 已注册 go、quit 和 help 的命令词集合
     */
    private static CommandWords createDefaultCommands()
    {
        CommandWords defaultCommands = new CommandWords();
        defaultCommands.addCommand("go");
        defaultCommands.addCommand("quit");
        defaultCommands.addCommand("help");
        return defaultCommands;
    }

    /**
     * 读取一行玩家输入并将其解析为命令。
     * <p>只读取前两个单词；未知命令会以命令词为 {@code null} 的
     * {@link Command} 返回。</p>
     *
     * @return 根据输入创建的命令对象
     * @throws java.util.NoSuchElementException 当标准输入已结束且没有可读取的行时
     * @throws IllegalStateException 当读取器已关闭时
     */
    public Command getCommand()
    {
        String inputLine;
        String word1 = null;
        String word2 = null;

        System.out.print("> ");

        inputLine = reader.nextLine();

        Scanner tokenizer = new Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();   
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        if(commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        else {
            return new Command(null, word2);
        }
    }

    /** 将全部有效命令输出到标准输出。 */
    public void showCommands()
    {
        commands.showAll();
    }
}
