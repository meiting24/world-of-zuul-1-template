package cn.edu.whut.sept.zuul;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.IntUnaryOperator;

/**
 * 控制 World of Zuul 文本冒险游戏。
 * <p>游戏对象创建并连接房间，初始化解析器，并分派玩家输入的命令。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Game
{
    /** 负责读取并解析玩家输入。 */
    private Parser parser;
    /** 游戏命令处理器，按命令词查找执行逻辑。 */
    private Map<String, CommandHandler> commandHandlers;
    /** 命令解析和帮助信息共用的命令词集合。 */
    private CommandWords commandWords;
    /** 成功移动前所在的房间，最近一次移动记录位于队首。 */
    private Deque<Room> roomHistory;
    /** 为传送房间选择候选落点索引。 */
    private IntUnaryOperator destinationIndexSelector;
    /** 玩家当前所在房间。 */
    private Room currentRoom;

    /**
     * 创建游戏，初始化校园地图和命令解析器。
     */
    public Game()
    {
        this(bound -> ThreadLocalRandom.current().nextInt(bound));
    }

    /**
     * 创建游戏并注入传送落点索引选择器，供可重复测试使用。
     *
     * @param destinationIndexSelector 给定候选数量后返回其中一个索引
     */
    Game(IntUnaryOperator destinationIndexSelector)
    {
        this.destinationIndexSelector = destinationIndexSelector;
        createRooms();
        commandHandlers = new LinkedHashMap<>();
        commandWords = new CommandWords();
        roomHistory = new ArrayDeque<>();
        registerCommand("go", this::handleGo);
        registerCommand("quit", this::quit);
        registerCommand("help", this::handleHelp);
        registerCommand("look", this::handleLook);
        registerCommand("back", this::handleBack);
        parser = new Parser(commandWords);
    }

    /**
     * 注册命令词及其执行处理器，供解析、帮助输出和命令分派共同使用。
     *
     * @param commandWord 用户输入的命令词
     * @param handler 对应命令处理器
     */
    private void registerCommand(String commandWord, CommandHandler handler)
    {
        commandWords.addCommand(commandWord);
        commandHandlers.put(commandWord, handler);
    }

    /** 命令处理器；返回值表示是否结束游戏。 */
    @FunctionalInterface
    private interface CommandHandler
    {
        /**
         * 执行命令处理逻辑。
         *
         * @param command 已解析的用户命令
         * @return 命令结束游戏时返回 {@code true}
         */
        boolean execute(Command command);
    }

    /**
     * 执行帮助命令。
     *
     * @param command 已解析的帮助命令
     * @return 始终返回 {@code false}，游戏继续运行
     */
    private boolean handleHelp(Command command)
    {
        printHelp();
        return false;
    }

    /**
     * 执行移动命令。
     *
     * @param command 已解析的移动命令
     * @return 始终返回 {@code false}，游戏继续运行
     */
    private boolean handleGo(Command command)
    {
        goRoom(command);
        return false;
    }

    /**
     * 显示当前房间描述、出口、物品和物品总重量。
     *
     * @param command 已解析的 look 命令
     * @return 始终返回 {@code false}，游戏继续运行
     */
    private boolean handleLook(Command command)
    {
        System.out.println(currentRoom.getLongDescription());
        if (currentRoom.getItems().isEmpty()) {
            System.out.println("Items: none");
        }
        else {
            System.out.println("Items:");
            for (Item item : currentRoom.getItems()) {
                System.out.printf(Locale.ROOT, "- %s: %s (%.2f kg)%n",
                        item.getName(), item.getDescription(), item.getWeightKg());
            }
            System.out.printf(Locale.ROOT, "Total item weight: %.2f kg%n",
                    currentRoom.getTotalItemWeightKg());
        }
        return false;
    }

    /**
     * 返回最近一次成功移动前所在的房间。
     *
     * @param command 已解析的 back 命令
     * @return 始终返回 {@code false}，游戏继续运行
     */
    private boolean handleBack(Command command)
    {
        if (command.hasSecondWord()) {
            System.out.println("Back does not take a direction.");
            return false;
        }

        Room previousRoom = roomHistory.pollFirst();
        if (previousRoom == null) {
            System.out.println("There is no previous room.");
            return false;
        }

        currentRoom = previousRoom;
        System.out.println(currentRoom.getLongDescription());
        return false;
    }

    /**
     * 创建地图中的房间、配置出口，并将起始位置设为校门外。
     */
    private void createRooms()
    {
        Room outside, theater, pub, lab, office;

        // create the rooms
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");
        TransportRoom transporter = new TransportRoom("inside the transport room",
                java.util.List.of(theater, lab, office));

        outside.addItem(new Item("campus map", "a folded map of the university", 0.20));
        outside.addItem(new Item("brass key", "a small key with a worn tag", 0.05));

        // initialise room exits
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);
        outside.setExit("up", transporter);

        theater.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        currentRoom = outside;  // start game outside
    }

    /**
     * 显示欢迎信息并重复处理命令，直到玩家成功退出。
     */
    public void play()
    {
        printWelcome();

        // Enter the main command loop.  Here we repeatedly read commands and
        // execute them until the game is over.

        boolean finished = false;
        while (! finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /** 输出欢迎信息、起始房间描述和出口。 */
    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 根据命令词分派游戏操作。
     *
     * @param command 已解析的玩家命令
     * @return 命令请求正常退出游戏时返回 {@code true}，否则返回 {@code false}
     */
    private boolean processCommand(Command command)
    {
        boolean wantToQuit = false;

        if(command.isUnknown()) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        CommandHandler handler = commandHandlers.get(command.getCommandWord());
        if (handler != null) {
            wantToQuit = handler.execute(command);
        }
        return wantToQuit;
    }

    /**
     * 执行 help 命令，输出游戏提示和有效命令列表。
     */
    private void printHelp()
    {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        parser.showCommands();
    }

    /**
     * 执行 go 命令，尝试沿指定方向移动。
     * <p>缺少方向或出口不存在时输出提示；出口存在时更新当前房间并显示其信息。</p>
     *
     * @param command 包含方向作为第二个单词的移动命令
     */
    private void goRoom(Command command)
    {
        if(!command.hasSecondWord()) {
            // if there is no second word, we don't know where to go...
            System.out.println("Go where?");
            return;
        }

        String direction = command.getSecondWord();

        // Try to leave current room.
        Room nextRoom = currentRoom.getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        }
        else {
            roomHistory.addFirst(currentRoom);
            if (nextRoom instanceof TransportRoom transporter) {
                int destinationIndex = destinationIndexSelector.applyAsInt(transporter.getDestinationCount());
                currentRoom = transporter.getDestination(destinationIndex);
                System.out.println("Transported to: " + currentRoom.getShortDescription());
            }
            else {
                currentRoom = nextRoom;
            }
            System.out.println(currentRoom.getLongDescription());
        }
    }

    /**
     * 执行 quit 命令并检查是否带有多余参数。
     *
     * @param command 玩家输入的退出命令
     * @return 命令没有第二个单词时返回 {@code true}；否则输出提示并返回 {@code false}
     */
    private boolean quit(Command command)
    {
        if(command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        else {
            return true;  // signal that we want to quit
        }
    }
}
