package cn.edu.whut.sept.zuul;

/**
 * 管理游戏可识别的命令词。
 * <p>有效命令集中定义，解析器使用本类判断输入是否合法并显示命令列表。</p>
 */
public class CommandWords
{
    /** 当前游戏支持的命令词。 */
    private static final String[] validCommands = {
            "go", "quit", "help"
    };

    /** 创建命令词表。 */
    public CommandWords()
    {
        // nothing to do at the moment...
    }

    /**
     * 检查给定字符串是否为有效命令词。
     *
     * @param aString 待检查的字符串
     * @return 字符串与某个有效命令相同时返回 {@code true}
     */
    public boolean isCommand(String aString)
    {
        for(int i = 0; i < validCommands.length; i++) {
            if(validCommands[i].equals(aString))
                return true;
        }
        return false;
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
