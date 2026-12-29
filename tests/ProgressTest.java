package app.mission.grid416;
import java.util.*;
import java.nio.file.*;

class ProgressTest {
    public static void main(String[] args) throws Exception {
        String expected = new String(Files.readAllBytes(Paths.get("tests/sequence.txt")), "UTF-8").trim();
        assert Arrays.toString(Progress.order).equals("[" + expected.replace(",", ", ") + "]");
        Set<String> marks = new HashSet<>();
        assert Progress.sum(marks).equals("0 / 86,736");
        for(int n : Progress.order) {
            assert n >= 1 && n <= 416;
            assert marks.add(Integer.toString(n));
        }
        assert Progress.count(marks).equals("416 / 416 completed");
        assert Progress.sum(marks).equals("86,736 / 86,736");
        marks = new HashSet<>(Arrays.asList("197 270 228 23 1 117 33 413 389 331".split(" ")));
        assert Progress.sum(marks).equals("2,002 / 86,736");
        assert Progress.count(marks).equals("10 / 416 completed");
        marks.remove("197");
        assert Progress.sum(marks).equals("1,805 / 86,736");
        Board custom=new Board(Board.parse("50, 50 100"),Collections.singleton("1"),false);
        assert custom.done(1) && !custom.done(0) && custom.amount().equals("50 / 200");
        Board original=new Board(Progress.order,new HashSet<>(Arrays.asList("252 119 52 328 352 211 1 301".split(" "))),true);
        assert original.balance().equals("85,120") && original.left().equals("408 left");
        System.out.println("Sequence, count, sum and undo checks passed.");
    }
}

