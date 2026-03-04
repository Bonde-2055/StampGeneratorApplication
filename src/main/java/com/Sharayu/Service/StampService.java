//package com.Sharayu.Service;


//
//import java.awt.*;
//import java.awt.geom.Ellipse2D;
//import java.awt.image.BufferedImage;
//
//import org.springframework.stereotype.Service;
//
//import com.Sharayu.Model.StampRequest;
//import com.Sharayu.Util.ColorUtil;
//
//@Service
//public class StampService {
//
//    public BufferedImage generateStamp(StampRequest req) {
//
//        int size = req.getSize();
//        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
//        Graphics2D g = image.createGraphics();
//
//        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
//
//        // Transparent background
//        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.0f));
//        g.fillRect(0, 0, size, size);
//
//        g.setComposite(AlphaComposite.SrcOver);
//        g.setStroke(new BasicStroke(10));
//        g.setColor(ColorUtil.getColor(req.getColor()));
//
//        int padding = 20;
//        int w = size - (padding * 2);
//
//        switch ((req.getShape() + "").toLowerCase()) {
//            case "rectangle":
//                g.drawRect(padding, padding, w, w);
//                break;
//
//            case "oval":
//                g.drawOval(padding, padding, w, w);
//                break;
//
//            default: // circle
//                Shape circle = new Ellipse2D.Float(padding, padding, w, w);
//                g.draw(circle);
//        }
//
//        // Text
//        g.setFont(new Font("Arial", Font.BOLD, size / 12));
//        FontMetrics metrics = g.getFontMetrics();
//
//        String text = req.getText() == null ? "" : req.getText();
//
//        int x = (size - metrics.stringWidth(text)) / 2;
//        int y = size / 2;
//
//        g.drawString(text, x, y);
//
//        g.dispose();
//        return image;
//    }
//}


package com.Sharayu.Service;

import com.Sharayu.Model.StampRequest;
import com.Sharayu.Util.ColorUtil;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.Random;

@Service
public class StampService {

    /**
     * ===== YOUR EXISTING METHOD (kept as-is) =====
     */
    public BufferedImage generateStamp(StampRequest req) {

        int size = req.getSize();
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setComposite(AlphaComposite.Clear);
        g.fillRect(0, 0, size, size);
        g.setComposite(AlphaComposite.SrcOver);

        g.setStroke(new BasicStroke(10));
        g.setColor(ColorUtil.getColor(req.getColor()));

        int padding = 20;
        int w = size - (padding * 2);

        switch ((req.getShape() + "").toLowerCase()) {
            case "rectangle":
                g.drawRect(padding, padding, w, w);
                break;
            case "oval":
                g.drawOval(padding, padding, w, w);
                break;
            default:
                Shape circle = new Ellipse2D.Float(padding, padding, w, w);
                g.draw(circle);
        }

        g.setFont(new Font("Arial", Font.BOLD, size / 12));
        FontMetrics metrics = g.getFontMetrics();

        String text = req.getText() == null ? "" : req.getText();

        int x = (size - metrics.stringWidth(text)) / 2;
        int y = size / 2;

        g.drawString(text, x, y);

        g.dispose();
        return image;
    }


    /**
     * ===== NEW METHOD — CURVED TEXT WITH DOUBLE RING =====
     */
    public BufferedImage generateRingStamp(
            String topArcText,
            String bottomArcText,
            String centerText,
            String shape,          // circle | rectangle
            String color,
            int size) {

        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Transparent background
        g.setComposite(AlphaComposite.Clear);
        g.fillRect(0, 0, size, size);
        g.setComposite(AlphaComposite.SrcOver);

        Color ink = ColorUtil.getColor(color);
        g.setColor(ink);

        int stroke = Math.max(4, size / 50);
        g.setStroke(new BasicStroke(stroke));

        int margin = size / 12;
        int cx = size / 2;
        int cy = size / 2;

        int outer = size - margin;
        int inner = size - (margin * 3);

        // ===== draw rings =====
        if ("rectangle".equalsIgnoreCase(shape)) {
            g.drawRect(margin, margin, outer - margin, outer - margin);
            g.drawRect(margin * 2, margin * 2, inner - margin, inner - margin);
        } else {
            g.drawOval(margin, margin, outer - margin, outer - margin);
            g.drawOval(margin * 2, margin * 2, inner - margin, inner - margin);
        }

        // ===== curved text =====
        g.setFont(new Font("Arial", Font.BOLD, size / 14));

        drawCurvedText(g, topArcText, cx, cy, (outer - margin) / 2 - stroke, true, ink);
        drawCurvedText(g, bottomArcText, cx, cy, (outer - margin) / 2 - stroke, false, ink);

        // ===== center text =====
        if (centerText != null && !centerText.isBlank()) {
            g.setFont(new Font("Arial", Font.BOLD, size / 12));
            FontMetrics fm = g.getFontMetrics();
            int tx = cx - (fm.stringWidth(centerText) / 2);
            int ty = cy + (fm.getAscent() / 2);
            g.drawString(centerText, tx, ty);
        }

        g.dispose();
        return image;
    }


    /**
     * Draw text along a circle arc
     */
    private void drawCurvedText(Graphics2D g,
                                String text,
                                int cx,
                                int cy,
                                double radius,
                                boolean top,
                                Color ink) {

        if (text == null || text.isBlank())
            return;

        char[] chars = text.toCharArray();
        double angleBetween = Math.toRadians(360.0 / (chars.length + 6)); // spacing
        double startAngle = top ? -Math.PI / 2 - (angleBetween * chars.length / 2)
                                :  Math.PI / 2 + (angleBetween * chars.length / 2);

        for (int i = 0; i < chars.length; i++) {

            double angle = top
                    ? startAngle + (angleBetween * i)
                    : startAngle - (angleBetween * i);

            double x = cx + radius * Math.cos(angle);
            double y = cy + radius * Math.sin(angle);

            AffineTransform old = g.getTransform();

            g.translate(x, y);
            g.rotate(angle + (top ? Math.PI / 2 : -Math.PI / 2));
            g.setColor(ink);
            g.drawString(String.valueOf(chars[i]), 0, 0);

            g.setTransform(old);
        }
    }
    
    
//    public BufferedImage generateCancelledStamp(String text, String color, int size) {
//
//        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
//        Graphics2D g = img.createGraphics();
//
//        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
//
//        // transparent background
//        g.setComposite(AlphaComposite.Src);
//
//        Color stampColor = switch (color.toLowerCase()) {
//            case "blue" -> new Color(20, 80, 180);
//            case "black" -> Color.BLACK;
//            default -> new Color(200, 0, 0); // red
//        };
//
//        g.setColor(stampColor);
//        g.setStroke(new BasicStroke(size * 0.08f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
//
//        int padding = (int)(size * 0.12);
//
//        // ----- Draw the BIG X -----
//        g.drawLine(padding, padding, size-padding, size-padding);
//        g.drawLine(size-padding, padding, padding, size-padding);
//
//        // ----- Draw Rectangle for text -----
//        int boxH = (int)(size * 0.18);
//        int boxY = (size/2) - (boxH/2);
//
//        g.drawRect((int)(size*0.12), boxY, (int)(size*0.76), boxH);
//
//        // ----- Draw Text -----
//        Font font = new Font("Arial Black", Font.BOLD, (int)(boxH*0.55));
//        g.setFont(font);
//
//        FontMetrics fm = g.getFontMetrics();
//        int textW = fm.stringWidth(text.toUpperCase());
//
//        int tx = (size/2) - (textW/2);
//        int ty = boxY + ((boxH - fm.getHeight())/2) + fm.getAscent();
//
//        g.drawString(text.toUpperCase(), tx, ty);
//
//        // ----- Add light grunge noise -----
//        g.setStroke(new BasicStroke(1f));
//        Random r = new Random();
//
//        for(int i=0;i< size*6;i++){
//            int x = r.nextInt(size);
//            int y = r.nextInt(size);
//            g.drawLine(x,y,x,y);
//        }
//
//        g.dispose();
//        return img;
//    }

    
    
    public BufferedImage generateCancelledStamp(String text, String color, int size) {

        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setComposite(AlphaComposite.Src);

        // pick color
        Color stampColor = switch (color.toLowerCase()) {
            case "blue" -> new Color(30, 80, 200);
            case "black" -> Color.BLACK;
            default -> new Color(190, 0, 0);   // RED
        };

        g.setColor(stampColor);

        float stroke = size * 0.08f;   // X thickness
        g.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        int pad = (int)(size * 0.12);

        // ------- DRAW BIG X (behind text bar) -------
        g.drawLine(pad, pad, size - pad, size - pad);
        g.drawLine(size - pad, pad, pad, size - pad);


        // ------- ROUNDED BAR --------
        int barHeight = (int)(size * 0.22);
        int barY = (size / 2) - (barHeight / 2);
        int barRadius = (int)(barHeight * 0.45);

        int barX = (int)(size * 0.08);
        int barWidth = (int)(size * 0.84);

        g.fillRoundRect(barX, barY, barWidth, barHeight, barRadius, barRadius);


        // ------- DRAW TEXT --------
        g.setColor(Color.WHITE);

        Font font = new Font("Arial Black", Font.BOLD, (int)(barHeight * 0.55));
        g.setFont(font);

        FontMetrics fm = g.getFontMetrics();
        int textWidth = fm.stringWidth(text.toUpperCase());

        int textX = (size / 2) - (textWidth / 2);
        int textY = barY + ((barHeight - fm.getHeight()) / 2) + fm.getAscent();

        g.drawString(text.toUpperCase(), textX, textY);

        g.dispose();
        return img;
    }

    
    

    public BufferedImage generateApprovedStamp(String text, String color, int size) {

        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color stampColor = switch (color.toLowerCase()) {
            case "blue" -> new Color(30, 80, 200);
            case "black" -> Color.BLACK;
            case "red" -> new Color(190,0,0);
            default -> new Color(20,150,50);   // GREEN
        };

        int cx = size / 2;
        int cy = size / 2;

        // ========= SCALLOPED EDGE =========
        g.setColor(stampColor);
        int rOuter = (int)(size * 0.46);
        int teeth = 48;

        Polygon scallop = new Polygon();
        for(int i=0;i<teeth;i++){
            double angle = Math.toRadians((360.0/teeth)*i);
            double rr = (i % 2 == 0)? rOuter : rOuter*0.90;
            scallop.addPoint(
                    cx + (int)(rr*Math.cos(angle)),
                    cy + (int)(rr*Math.sin(angle))
            );
        }
        g.fillPolygon(scallop);


        // ========= INNER CIRCLE =========
        int rInner = (int)(size*0.38);

        g.setColor(Color.WHITE);
        g.fillOval(cx-rInner, cy-rInner, rInner*2, rInner*2);

        g.setColor(stampColor);
        g.setStroke(new BasicStroke(size*0.02f));
        g.drawOval(cx-rInner, cy-rInner, rInner*2, rInner*2);

        int rText = (int)(size*0.32);


        // ========= CURVED TOP TEXT =========
        drawArcText(g, text.toUpperCase(), cx, cy, rText, -120, 60, stampColor, (int)(size*0.06));

        // ========= CURVED BOTTOM TEXT (REVERSED ARC) =========
        drawArcText(g, text.toUpperCase(), cx, cy, rText, 120, 240, stampColor, (int)(size*0.06));


        // ========= DIAGONAL BAR =========
        g.rotate(Math.toRadians(-12), cx, cy);

        int barH = (int)(size*0.16);
        int barW = (int)(size*0.85);

        g.setColor(stampColor);
        RoundRectangle2D bar = new RoundRectangle2D.Float(
                cx-(barW/2),
                cy-(barH/2),
                barW,
                barH,
                barH*0.5f,
                barH*0.5f
        );
        g.fill(bar);


        // ========= BIG TEXT =========
        g.setColor(Color.WHITE);
        Font big = new Font("Arial Black", Font.BOLD, (int)(barH*0.7));
        g.setFont(big);

        FontMetrics fm = g.getFontMetrics();
        int tw = fm.stringWidth(text.toUpperCase());
        int th = fm.getAscent();

        g.drawString(text.toUpperCase(), cx-(tw/2), cy+(th/3));

        g.dispose();
        return img;
    }


    // ========= HELPER: CURVED TEXT =========
    private void drawArcText(Graphics2D g, String text, int cx, int cy,
                             double radius, double startAngle, double endAngle,
                             Color c, int fontSize) {

        g.setColor(c);
        g.setFont(new Font("Arial Black", Font.BOLD, fontSize));

        double angleRange = Math.toRadians(endAngle - startAngle);
        double angleStart = Math.toRadians(startAngle);

        FontMetrics fm = g.getFontMetrics();
        double totalWidth = 0;

        for(char ch : text.toCharArray()) totalWidth += fm.charWidth(ch);

        double charAngle = angleRange / totalWidth;

        double curAngle = angleStart;

        for(char ch : text.toCharArray()){

            String s = String.valueOf(ch);
            double w = fm.charWidth(ch);

            double theta = curAngle + w*charAngle/2;

            double x = cx + radius * Math.cos(theta);
            double y = cy + radius * Math.sin(theta);

            g.translate(x, y);
            g.rotate(theta + Math.PI/2);

            g.drawString(s, -fm.charWidth(ch)/2f, 0);

            g.rotate(-(theta + Math.PI/2));
            g.translate(-x, -y);

            curAngle += w*charAngle;
        }
    }
}
