package cn.edu.whut.sept.zuul;

/**
 * 文本冒险游戏的程序入口。
 * <p>创建游戏控制器并启动主循环。</p>
 */
public class Main {

    /**
     * 防止创建入口类实例。
     */
    private Main() {
    }

    /**
     * 启动 World of Zuul 游戏。
     *
     * @param args 命令行参数；当前程序不使用这些参数
     */
    public static void main(String[] args) {
        // 创建并启动游戏控制器。
        Game game = new Game();
        game.play();
    }
}
