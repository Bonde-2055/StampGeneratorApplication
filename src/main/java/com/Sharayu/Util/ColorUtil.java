package com.Sharayu.Util;

//public class ColorUtil {
//
//}
//package com.example.stamp.util;

import java.awt.*;

public class ColorUtil {

    public static Color getColor(String input) {
        if (input == null) return Color.BLACK;

        switch (input.toLowerCase()) {
            case "red": return new Color(200, 0, 0);
            case "blue": return new Color(0, 50, 180);
            default: return Color.BLACK;
        }
    }
}
