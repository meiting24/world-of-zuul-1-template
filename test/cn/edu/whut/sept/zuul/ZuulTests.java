package cn.edu.whut.sept.zuul;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/** 使用 JDK 自带断言的 World of Zuul 回归测试入口。 */
public final class ZuulTests
{
    private ZuulTests()
    {
    }

    /** 运行全部回归用例。 */
    public static void main(String[] args)
    {
        testRoomExits();
        testCommandWords();
        testParser();
        testGameCommands();
        System.out.println("All Zuul tests passed.");
    }

    private static void testRoomExits()
    {
        Room outside = new Room("outside");
        Room theater = new Room("in a lecture theater");
        outside.setExit("east", theater);

        check(outside.getExit("east") == theater, "east exit should lead to the theater");
        check(outside.getExit("west") == null, "unset exit should be absent");
        check(outside.getLongDescription().contains("Exits: east"), "description should list exits");
    }

    private static void testCommandWords()
    {
        CommandWords words = new CommandWords();
        words.addCommand("look");
        words.addCommand("look");
        check(words.isCommand("look"), "registered command should be recognized");
        check(!words.isCommand("go"), "unregistered command should not be recognized");

        boolean rejectedBlankCommand = false;
        try {
            words.addCommand("  ");
        }
        catch (IllegalArgumentException expected) {
            rejectedBlankCommand = true;
        }
        check(rejectedBlankCommand, "blank command should be rejected");
    }

    private static void testParser()
    {
        withConsoleInput("go east\nunknown west\n", () -> {
            Parser parser = new Parser();
            Command move = parser.getCommand();
            Command unknown = parser.getCommand();
            check("go".equals(move.getCommandWord()), "parser should read the command word");
            check("east".equals(move.getSecondWord()), "parser should read the second word");
            check(unknown.isUnknown(), "parser should mark an unknown command");
            check("west".equals(unknown.getSecondWord()), "unknown command should retain its second word");
        });
    }

    private static void testGameCommands()
    {
        String output = captureConsole("help\ngo east\ngo west\ngo north\nunknown\nquit now\nquit\n");
        check(output.contains("Your command words are:"), "help should display the command list");
        check(output.contains("go  quit  help"), "help should display registered commands in order");
        check(output.contains("You are in a lecture theater."), "go east should enter the theater");
        check(output.contains("You are outside the main entrance of the university."),
                "go west should return outside");
        check(output.contains("There is no door!"), "invalid direction should report no door");
        check(output.contains("I don't know what you mean..."), "unknown command should be rejected");
        check(output.contains("Quit what?"), "quit with an argument should not end the game");
        check(output.contains("Thank you for playing.  Good bye."), "quit should end the game");
    }

    private static String captureConsole(String input)
    {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        withConsoleInput(input, () -> {
            PrintStream originalOut = System.out;
            try (PrintStream captured = new PrintStream(output, true, StandardCharsets.UTF_8)) {
                System.setOut(captured);
                new Game().play();
            }
            finally {
                System.setOut(originalOut);
            }
        });
        return output.toString(StandardCharsets.UTF_8);
    }

    private static void withConsoleInput(String input, Runnable action)
    {
        InputStream originalIn = System.in;
        try {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            action.run();
        }
        finally {
            System.setIn(originalIn);
        }
    }

    private static void check(boolean condition, String message)
    {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
