package Components;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Component
public class RespSerializer {
    public void printWorking() {
        System.out.println("---------------------------------------------");
    }

    public String returnString() {
        return "hi";
    }

    public byte[] encodeBulkString(String s) {
        byte[] bytes = s.getBytes(StandardCharsets.UTF_8);
        return ("$" + bytes.length + "\r\n" + s + "\r\n").getBytes(StandardCharsets.UTF_8);
    }

    public List<String[]> deserialize(byte[] data) {
        List<String[]> commands = new ArrayList<>();
        int i = 0;

        while (i < data.length) {
            if (data[i] != '*') {
                throw new IllegalArgumentException("Expected '*' at index " + i);
            }

            int[] next = new int[1];
            int count = parseLength(data, i + 1, next);
            i = next[0];

            if (count == -1) {
                continue; // null array (*-1\r\n)
            }
            if (count < -1) {
                throw new IllegalArgumentException("Invalid array length: " + count);
            }
            if (count > data.length - i) {
                throw new IllegalArgumentException("Array length exceeds remaining payload: " + count);
            }

            String[] args = new String[count];
            for (int j = 0; j < count; j++) {
                if (i >= data.length || data[i] != '$') {
                    throw new IllegalArgumentException("Expected '$' at index " + i);
                }

                int len = parseLength(data, i + 1, next);
                i = next[0];

                if (len == -1) {
                    args[j] = null; // null bulk string ($-1\r\n)
                    continue;
                }
                if (len < -1) {
                    throw new IllegalArgumentException("Invalid bulk string length: " + len);
                }
                if (data.length - i < 2 || len > data.length - i - 2
                        || data[i + len] != '\r' || data[i + len + 1] != '\n') {
                    throw new IllegalArgumentException("Truncated or malformed bulk string at index " + i);
                }

                args[j] = new String(data, i, len, StandardCharsets.UTF_8);
                i += len + 2;
            }

            commands.add(args);
        }

        return commands;
    }

    private int parseLength(byte[] data, int start, int[] nextIndex) {
        int i = start;
        while (i + 1 < data.length && !(data[i] == '\r' && data[i + 1] == '\n')) {
            i++;
        }
        if (i + 1 >= data.length) {
            throw new IllegalArgumentException("Unterminated length at index " + start);
        }
        if (i == start) {
            throw new IllegalArgumentException("Empty length at index " + start);
        }

        int pos = start;
        if (data[pos] == '-') {
            pos++;
            if (pos == i) {
                throw new IllegalArgumentException("Invalid length '-' at index " + start);
            }
        }
        while (pos < i) {
            if (data[pos] < '0' || data[pos] > '9') {
                throw new IllegalArgumentException("Non-digit byte in length at index " + pos);
            }
            pos++;
        }

        String num = new String(data, start, i - start, StandardCharsets.US_ASCII);
        nextIndex[0] = i + 2;
        try {
            return Integer.parseInt(num);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Length out of integer range: " + num, e);
        }
    }
}
