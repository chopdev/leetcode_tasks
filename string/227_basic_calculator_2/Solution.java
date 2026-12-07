/**
 227. Basic Calculator II
 https://leetcode.com/problems/basic-calculator-ii/description/

 Implement a basic calculator to evaluate a simple expression string.

 The expression string contains only non-negative integers, +, -, *, / operators and empty spaces . The integer division should truncate toward zero.

 Example 1:

 Input: "3+2*2"
 Output: 7
 Example 2:

 Input: " 3/2 "
 Output: 1
 Example 3:

 Input: " 3+5 / 2 "
 Output: 5
 Note:

 You may assume that the given expression is always valid.
 Do not use the eval built-in library function.

 My example:
 "3 + 2*2/4 *5 +6 -10/3/3" = 3+5+6-1=13
* */
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Stack;

class Solution {

    /*
     Process each operator and operand together, e.g. *4, -3, +5, /6.
     A term groups numbers joined by * or /:
     -4+6*2/4+10/2 splits into -4, +6*2/4, +10/2.

     Examples: "3+2*2", "3".
    */
    public int calculate(String s) {
        long sum = 0;
        long term = 0;
        long number = 0;
        char prevOperator = '+';

        String exp = s.replace(" ", "");

        for (int i = 0; i <= exp.length(); i++) {
            char curr = i == exp.length() ? '+' : exp.charAt(i); // process the last number

            if (curr <= '9' && curr >= '0') {
                number = number * 10 + (curr - '0');
                continue; // continue to build number
            }

            if (prevOperator == '+') {
                sum += term;
                term = number;
            } else if (prevOperator == '-') {
                sum += term;
                term = -number;
            } else if (prevOperator == '*') {
                term *= number;
            } else if (prevOperator == '/') {
                term /= number;
            }

            number = 0;
            prevOperator = curr;
        }

        return (int) (sum + term);
    }

    /*
     My initial solution:
     " 4 + 6*4/ 2 - 10 /5" = 4 + 12 - 2 = 14

     Remove spaces and use stacks to track operators and numbers.
     Evaluate * and / immediately because they have higher priority.
     Parse the first number, then operator -> number repeatedly.

     O(N) time, O(N) space.
    */
    public int calculate2222(String s) {
        String exp = s.replace(" ", "");
        if (exp.equals("")) return 0;

        Deque<Long> numbers = new ArrayDeque<>();
        Deque<Character> operands = new ArrayDeque<>();

        StringBuilder numb = new StringBuilder();

        // Parse first number.
        int j = exp.charAt(0) == '-' ? 1 : 0;
        if (exp.charAt(0) == '-') numb.append('-');
        for (; j < exp.length(); j++) {
            char curr = exp.charAt(j);
            if (isOperand(curr)) break;
            numb.append(curr);
        }
        numbers.addLast(Long.parseLong(numb.toString()));
        numb = new StringBuilder();

        for (int i = j; i < exp.length(); i++) {
            operands.addLast(exp.charAt(i));
            int k = i + 1;
            for (; k < exp.length(); k++) {
                char curr = exp.charAt(k);
                if (isOperand(curr)) break;
                numb.append(curr);
            }

            long secondNumber = Long.parseLong(numb.toString());
            numb = new StringBuilder();
            i = k - 1;

            if (isHighPriority(operands.peekLast())) {
                long firstNumber = numbers.removeLast();
                char operand = operands.removeLast();

                if (operand == '*') numbers.addLast(firstNumber * secondNumber);
                else numbers.addLast(firstNumber / secondNumber);
            } else {
                numbers.addLast(secondNumber);
            }
        }

        while (!operands.isEmpty()) {
            char operand = operands.removeFirst();
            long firstNumber = numbers.removeFirst();
            long secondNumber = numbers.removeFirst();

            if (operand == '+') numbers.addFirst(firstNumber + secondNumber);
            else numbers.addFirst(firstNumber - secondNumber);
        }

        long res = numbers.peekLast();
        return (int) res;
    }

    boolean isOperand(char operand) {
        return operand == '-' || operand == '+' || operand == '*' || operand == '/';
    }

    boolean isHighPriority(char operand) {
        return operand == '*' || operand == '/';
    }

    // Previous solution, retained for reference.
    public int calculatePrevious(String s) {
        StringBuilder expr = new StringBuilder();
        // remove whitespaces and change - on +- for initial string
        for (int i = 0; i < s.length(); i++) {
            if(s.charAt(i) == ' ') continue;
            if(s.charAt(i) == '-') expr.append("+-");
            else expr.append(s.charAt(i));
        }
        s = expr.toString();
        return calculatePluses(s.split("\\+")); // split by pluses and calculate
    }

    int calculatePluses(String[] pluses) {
        int val = 0;
        for (String operand : pluses) {
            if(operand.isEmpty()) continue;
            val += calculateOther(operand);
        }
        return val;
    }

    int calculateOther(String expr) {
        StringBuilder sb = new StringBuilder();

        Queue<Character> operations = new LinkedList<>();
        Queue<String> numbers = new LinkedList<>();

        for (int i = 0; i < expr.length(); i++) {
            char tmp = expr.charAt(i);
            if(tmp == '/' || tmp == '*') {
                operations.add(tmp);
                numbers.add(sb.toString());
                sb = new StringBuilder();
            }
            else
                sb.append(tmp);
        }

        numbers.add(sb.toString());
        int curr = Integer.parseInt(numbers.poll());
        for(String numb : numbers) {
            char operation = operations.poll();
            if(operation == '*')
                curr *= Integer.parseInt(numb);
            else
                curr /= Integer.parseInt(numb);
        }

        return curr;
    }



    // Not mine solution
    // https://leetcode.com/problems/basic-calculator-ii/discuss/63003/Share-my-java-solution
    public int calculatePreviousStack(String s) {
        Stack<Integer> operands = new Stack<>(); // stack with operands we need to add
        int currNumb = 0;
        char sign = '+';
        for (int i = 0; i < s.length(); i++) {
            char currChar = s.charAt(i);
            if(Character.isDigit(currChar)) {
                currNumb = currNumb * 10 + currChar - '0';
            }
            else if(currChar != ' ') {
                doOperation(operands, sign, currNumb);
                sign = currChar;  // remembering current sign
                currNumb = 0;  // clear current number
            }
        }

        doOperation(operands, sign, currNumb);
        int res = 0;
        for(int n: operands) res += n;

        return res;
    }

    private void doOperation(Stack<Integer> operands, char sign, int currNumb) {
        switch (sign) {
            case '+': operands.push(currNumb); break;
            case '-': operands.push(-currNumb); break;
            case '*': operands.push(operands.pop() * currNumb); break;
            case '/': operands.push(operands.pop() / currNumb); break;
        }
    }
}
