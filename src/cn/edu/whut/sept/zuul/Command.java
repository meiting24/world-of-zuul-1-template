package cn.edu.whut.sept.zuul;

/**
 * 保存解析器从一行输入中识别出的命令词和第二个单词。
 * <p>如果命令词无效，命令词字段为 {@code null}。</p>
 */
public class Command
{
    /** 有效命令词；未知命令时为 {@code null}。 */
    private String commandWord;
    /** 命令的第二个单词；用户未输入时为 {@code null}。 */
    private String secondWord;

    /**
     * 创建一条解析后的命令。
     *
     * @param firstWord 命令词；未知命令时为 {@code null}
     * @param secondWord 命令的可选第二个单词
     */
    public Command(String firstWord, String secondWord)
    {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 获取命令词。
     *
     * @return 命令词；未知命令时返回 {@code null}
     */
    public String getCommandWord()
    {
        return commandWord;
    }

    /**
     * 获取命令的第二个单词。
     *
     * @return 第二个单词；未提供时返回 {@code null}
     */
    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 判断命令词是否未知。
     *
     * @return 命令词为 {@code null} 时返回 {@code true}
     */
    public boolean isUnknown()
    {
        return (commandWord == null);
    }

    /**
     * 判断命令是否包含第二个单词。
     *
     * @return 存在第二个单词时返回 {@code true}
     */
    public boolean hasSecondWord()
    {
        return (secondWord != null);
    }
}
