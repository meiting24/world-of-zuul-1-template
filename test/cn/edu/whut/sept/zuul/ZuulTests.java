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
        testRoomItems();
        testCommandWords();
        testParser();
        testGameCommands();
        testBackCommand();
        testTransportRoom();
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

    private static void testRoomItems()
    {
        Room room = new Room("an empty room");
        Item first = new Item("map", "a paper map", 0.20);
        Item second = new Item("key", "a brass key", 0.05);
        room.addItem(first);
        room.addItem(second);

        check(room.getItems().size() == 2, "room should hold multiple items");
        check(room.getItems().get(0) == first, "room should retain its items");
        check(Math.abs(room.getTotalItemWeightKg() - 0.25) < 0.0001,
                "room should calculate total item weight");
        boolean listIsReadOnly = false;
        try {
            room.getItems().add(new Item("book", "a notebook", 0.3));
        }
        catch (UnsupportedOperationException expected) {
            listIsReadOnly = true;
        }
        check(listIsReadOnly, "room item list should not be externally mutable");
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
        String output = captureConsole("help\nlook\ngo east\nlook\ngo west\ngo north\nunknown\nquit now\nquit\n");
        check(output.contains("Your command words are:"), "help should display the command list");
        check(output.contains("go  quit  help  look"), "help should display registered commands in order");
        check(output.contains("campus map: a folded map of the university (0.20 kg)"),
                "look should list starting room items and their weight");
        check(output.contains("Total item weight: 0.25 kg"), "look should display total item weight");
        check(output.contains("You are in a lecture theater."), "go east should enter the theater");
        check(output.contains("Items: none"), "look should report that the theater is empty");
        check(output.contains("You are outside the main entrance of the university."),
                "go west should return outside");
        check(output.contains("There is no door!"), "invalid direction should report no door");
        check(output.contains("I don't know what you mean..."), "unknown command should be rejected");
        check(output.contains("Quit what?"), "quit with an argument should not end the game");
        check(output.contains("Thank you for playing.  Good bye."), "quit should end the game");
    }

    private static void testBackCommand()
    {
        String output = captureConsole("back\ngo north\nback\ngo south\ngo east\nback\nback\nback\nback east\nquit\n");
        check(occurrences(output, "There is no previous room.") == 3,
                "back should report an empty history before movement and after using it");
        check(output.contains("There is no door!"), "invalid movement should be rejected");
        check(output.contains("You are in the computing admin office."),
                "go south then east should reach the office");
        check(occurrences(output, "You are in a computing lab.") == 2,
                "first back should return from office to lab");
        check(occurrences(output, "You are outside the main entrance of the university.") == 2,
                "second back should return from lab to the entrance");
        check(output.contains("Back does not take a direction."),
                "back with an extra word should display a usage message");
    }

    private static int occurrences(String text, String sought)
    {
        int count = 0;
        int index = 0;
        while ((index = text.indexOf(sought, index)) >= 0) {
            count++;
            index += sought.length();
        }
        return count;
    }

    private static void testTransportRoom()
    {
        Room first = new Room("first landing");
        Room second = new Room("second landing");
        TransportRoom transport = new TransportRoom("transport entrance", java.util.List.of(first, second));
        check(transport.getDestinationCount() == 2, "transport room should retain all candidates");
        check(transport.getDestination(0) == first, "first candidate should be available");
        check(transport.getDestination(1) == second, "second candidate should be available");

        String firstLanding = captureConsole("go up\nlook\nback\nquit\n", bound -> 0);
        String secondLanding = captureConsole("go up\nlook\nback\nquit\n", bound -> bound - 1);
        check(firstLanding.contains("Transported to: in a lecture theater"),
                "transport should report the selected first landing");
        check(secondLanding.contains("Transported to: in the computing admin office"),
                "transport should report the selected last landing");
        check(firstLanding.contains("You are outside the main entrance of the university."),
                "one back should return from transport to the entrance");
        check(secondLanding.contains("You are outside the main entrance of the university."),
                "transport should count as one move in back history");
    }

    private static String captureConsole(String input)
    {
        return captureConsole(input, null);
    }

    private static String captureConsole(String input, java.util.function.IntUnaryOperator selector)
    {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        withConsoleInput(input, () -> {
            PrintStream originalOut = System.out;
            try (PrintStream captured = new PrintStream(output, true, StandardCharsets.UTF_8)) {
                System.setOut(captured);
                if (selector == null) {
                    new Game().play();
                }
                else {
                    new Game(selector).play();
                }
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
