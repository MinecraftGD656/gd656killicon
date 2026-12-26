package org.mods.gd656killicon.profile;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import javax.imageio.ImageIO;

/** Decode dimensions before pixels; store a 64px PNG with a predictable texture/memory cost. */
public final class ProfileImages {
    private ProfileImages() {}
    public static byte[] normalize(byte[] input,int maxDimension)throws IOException {
        if(input.length==0)return input;
        try(var stream=ImageIO.createImageInputStream(new ByteArrayInputStream(input))){
            var readers=ImageIO.getImageReaders(stream);
            if(!readers.hasNext())throw new IOException("请选择 PNG 或 JPEG 图片");
            var reader=readers.next();
            try {
                String format=reader.getFormatName();
                if(!format.equalsIgnoreCase("png")&&!format.equalsIgnoreCase("jpeg"))throw new IOException("请选择 PNG 或 JPEG 图片");
                reader.setInput(stream,true,true);int width=reader.getWidth(0),height=reader.getHeight(0);
                if(width<1||height<1||width>maxDimension||height>maxDimension)throw new IOException("头像尺寸超过 "+maxDimension+" 像素");
                var source=reader.read(0);var target=new BufferedImage(64,64,BufferedImage.TYPE_INT_ARGB);var g=target.createGraphics();
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                int side=Math.min(width,height),x=(width-side)/2,y=(height-side)/2;
                g.drawImage(source,0,0,64,64,x,y,x+side,y+side,null);g.dispose();
                var output=new ByteArrayOutputStream();ImageIO.write(target,"png",output);return output.toByteArray();
            } finally {reader.dispose();}
        }
    }
}
