package Components;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Component
public class RespSerializer {
    public int getParts(char [] dataArr, int i, String[] aubArray)
    {
        int j = 0;

        while (i < dataArr.length && j < aubArray.length) {
            if (dataArr[i] == '$') {
                //bulk String
                ++i;

                String partLength = "";
                while (i < dataArr.length && Character.isDigit(dataArr[i])) {
                    partLength += dataArr[i];
                    i++;
                }

                i += 2;
                String part = "";

                for (int k = 0; k < Integer.parseInt(partLength); ++k) {
                    part += dataArr[i++];
                }
                i += 2;
                aubArray[j++] = part;
            }
        }

        return i;
    }
    public void printWorking(){
        System.out.println("---------------------------------------------");
    }
    public String returnString()
    {
        return "hi";
    }

    public List<String[]> deseralize(byte[] command)
    {
        String data = new String(command, StandardCharsets.UTF_8);
        char[] dataArr = data.toCharArray();

        List<String[]> res = new ArrayList<>();

        int i = 0;
        while(i < dataArr.length)
        {
            char curr = dataArr[i];

            if (curr == '*')
            {
                String arrLen = "";
                ++i;
                while (i < dataArr.length && Character.isDigit(dataArr[i]))
                {
                    arrLen += dataArr[i++];
                }
                i+=2;

                if (dataArr[i] == '*')
                {
                    for (int t = 0; t < Integer.parseInt(arrLen); ++i)
                    {
                        String nestedLen = "";
                        i++;

                        while (i < dataArr.length && Character.isDigit(dataArr[i]))
                        {
                            nestedLen += dataArr[i++];
                        }
                        i+=2;
                        String[] subArray = new String[Integer.parseInt(nestedLen)];

                        i = getParts(dataArr, i, subArray);
                        res.add(subArray);
                    }
                }

                else {
                    String[] subArray = new String[Integer.parseInt(arrLen)];

                    i = getParts(dataArr, i, subArray);
                    res.add(subArray);
                }
            }
            ++i;
        }

        return res;


    }
}
