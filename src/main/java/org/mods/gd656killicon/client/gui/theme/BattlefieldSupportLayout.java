package org.mods.gd656killicon.client.gui.theme;

import java.util.List;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.*;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;

/** Six stable sectors with a dead zone, explicit confirmation and real server costs. */
public final class BattlefieldSupportLayout {
    public record Entry(String kind,String id,String name,String type,String subtitle,String detail,String action,int cost,boolean available){public String key(){return kind+":"+id;}}
    public record State(String room,String team,int earned,int spent,int points,String status,List<Entry> entries,int page,int selected,boolean loading) {}
    public interface Canvas extends BattlefieldDeploymentLayout.Canvas {void polygon(float[] points,int color);void supportIcon(String kind,String type,Rect r,int color);}
    public static final int PAGE_SIZE=6;
    private static final float CX=359,CY=276,INNER=78,OUTER=164;
    public static final Rect CONFIRM=new Rect(277,457,164,30),CLOSE=new Rect(34,495,96,26),REFRESH=new Rect(795,495,130,26),PREVIOUS=new Rect(158,457,85,30),NEXT=new Rect(476,457,85,30);
    private static final float[][] SECTORS=new float[6][];
    private static final float[][] FACETS=new float[6][];
    static {for(int i=0;i<6;i++){float[] p=new float[52];int at=0;for(int side=0;side<2;side++)for(int step=0;step<=12;step++){double a=Math.toRadians(-120+i*60+3+(side==0?step:12-step)*54/12.0);float r=side==0?OUTER:INNER;p[at++]=CX+(float)Math.cos(a)*r;p[at++]=CY+(float)Math.sin(a)*r;}SECTORS[i]=p;float k=1/(float)Math.cos(Math.toRadians(27));FACETS[i]=new float[]{p[0],p[1],p[24],p[25],CX+(p[26]-CX)*k,CY+(p[27]-CY)*k,CX+(p[50]-CX)*k,CY+(p[51]-CY)*k};}}
    private BattlefieldSupportLayout() {}
    public static int pages(int entries){return Math.max(1,(entries+PAGE_SIZE-1)/PAGE_SIZE);}
    public static int hit(double x,double y){
        double dx=x-CX,dy=y-CY,r=Math.hypot(dx,dy);if(r<INNER||r>OUTER)return -1;
        double degrees=(Math.toDegrees(Math.atan2(dy,dx))+120+360)%360;int sector=(int)(degrees/60);double within=degrees-sector*60;
        return within>=3&&within<57?sector:-1;
    }
    public static int hit(Theme theme,double x,double y){
        int slot=hit(x,y);if(slot<0||theme!=Theme.BF6)return slot;
        float[] p=FACETS[slot];boolean inside=false;
        for(int i=0,j=p.length-2;i<p.length;j=i,i+=2)if((p[i+1]>y)!=(p[j+1]>y)&&x<(p[j]-p[i])*(y-p[i+1])/(p[j+1]-p[i+1])+p[i])inside=!inside;
        return inside?slot:-1;
    }
    public static Rect tile(int slot){double a=Math.toRadians(-90+slot*60);float r=119;return new Rect(CX+(float)Math.cos(a)*r-51,CY+(float)Math.sin(a)*r-34,102,68);}
    public static Rect tile(Theme theme,int slot){if(theme!=Theme.BF6)return tile(slot);double a=Math.toRadians(-90+slot*60);float r=112;return new Rect(CX+(float)Math.cos(a)*r-51,CY+(float)Math.sin(a)*r-32,102,64);}
    public static boolean inside(Rect r,double x,double y){return x>=r.x()&&x<r.x()+r.w()&&y>=r.y()&&y<r.y()+r.h();}
    public static void render(Canvas c,Theme theme,State state,double mouseX,double mouseY,float entrance){
        var p=BattlefieldUiTheme.basePalette(theme);int ink=theme==Theme.BF2042?0xff50f5d6:p.text();float reveal=Math.max(0,Math.min(1,entrance));
        c.rect(0,0,960,540,theme==Theme.BF1?0x98151b1e:theme==Theme.BF2042?0xc004151c:0xc10b1116);
        c.fitted("呼叫增援",theme==Theme.BF1?Face.LIGHT:Face.HEADING,29,new Rect(35,27,560,42),ink,Align.LEFT);
        c.fitted(state.room()+"  /  "+state.team(),Face.TEXT,12,new Rect(35,76,740,24),p.muted(),Align.LEFT);c.line(35,108,925,108,.8f,p.line());
        int offset=state.page()*PAGE_SIZE;
        for(int slot=0;slot<6&&offset+slot<state.entries().size();slot++){
            var e=state.entries().get(offset+slot);boolean selected=offset+slot==state.selected(),available=e.available()&&state.points()>=e.cost();
            int fill=selected?p.selection():theme==Theme.BF1?0xb42b3035:theme==Theme.BF2042?0xd7093339:0xd21b252b;
            float[] sector=theme==Theme.BF6?FACETS[slot]:SECTORS[slot];c.polygon(sector,alpha(fill,reveal));
            if(theme!=Theme.BF1||selected){int edge=alpha(selected?ink:p.line(),reveal);for(int i=0;i<sector.length;i+=2){int next=(i+2)%sector.length;c.line(sector[i],sector[i+1],sector[next],sector[next+1],theme==Theme.BF2042?.55f:.8f,edge);}}
            Rect tile=tile(theme,slot);int color=selected?p.onSelection():available?ink:p.muted();float icon=theme==Theme.BF6?26:30;
            c.supportIcon(e.kind(),e.type(),new Rect(tile.x()+(tile.w()-icon)/2,tile.y()+2,icon,icon),alpha(color,reveal));
            c.fitted(e.name(),Face.TEXT,12,new Rect(tile.x(),tile.y()+(theme==Theme.BF6?31:35),tile.w(),19),alpha(color,reveal),Align.CENTER);
            c.fitted(Integer.toString(e.cost()),Face.NUMBER,11,new Rect(tile.x(),tile.y()+(theme==Theme.BF6?49:54),tile.w(),15),alpha(color,reveal),Align.CENTER);
            if(!available){float x=tile.x()+83,y=tile.y()+4;c.rect(x,y+5,7,6,alpha(color,reveal));c.line(x+1,y+5,x+1,y+1,1,alpha(color,reveal));c.line(x+1,y+1,x+6,y+1,1,alpha(color,reveal));c.line(x+6,y+1,x+6,y+5,1,alpha(color,reveal));}
        }
        c.fitted("可用个人积分",Face.TEXT,12,new Rect(CX-72,CY-31,144,22),p.muted(),Align.CENTER);
        c.fitted(Integer.toString(state.points()),Face.NUMBER,33,new Rect(CX-72,CY-7,144,48),ink,Align.CENTER);
        c.fitted("已使用  "+state.spent(),Face.TEXT,10,new Rect(CX-72,CY+44,144,20),p.muted(),Align.CENTER);
        boolean valid=state.selected()>=0&&state.selected()<state.entries().size();
        if(valid){var e=state.entries().get(state.selected());
            c.line(601,143,601,438,.7f,p.line());c.supportIcon(e.kind(),e.type(),new Rect(637,141,55,55),ink);
            c.fitted(e.name(),theme==Theme.BF1?Face.LIGHT:Face.HEADING,25,new Rect(635,213,284,58),ink,Align.LEFT);
            wrapped(c,e.subtitle(),14,new Rect(637,279,282,43),p.text());
            wrapped(c,e.detail(),12,new Rect(637,329,282,60),p.muted());
            boolean callable=e.available()&&state.points()>=e.cost();String label=callable?e.action().isBlank()?"确认呼叫":e.action():state.points()<e.cost()?"积分不足":"暂不可用";
            org.mods.gd656killicon.client.profile.ProfileLayout.button(c,theme,p,label,CONFIRM,callable,inside(CONFIRM,mouseX,mouseY),false);
            c.fitted("消耗  "+e.cost(),Face.TEXT,14,new Rect(637,407,282,27),p.text(),Align.LEFT);
        }else c.fitted(state.loading()?"正在同步支援数据":state.status().isBlank()?"本房间暂无可呼叫支援":state.status(),Face.TEXT,17,new Rect(605,222,314,100),p.text(),Align.LEFT);
        int pages=pages(state.entries().size());if(pages>1){
            org.mods.gd656killicon.client.profile.ProfileLayout.button(c,theme,p,"上一页",PREVIOUS,state.page()>0,inside(PREVIOUS,mouseX,mouseY),false);
            org.mods.gd656killicon.client.profile.ProfileLayout.button(c,theme,p,"下一页",NEXT,state.page()+1<pages,inside(NEXT,mouseX,mouseY),false);
            c.fitted((state.page()+1)+" / "+pages,Face.NUMBER,10,new Rect(307,440,104,15),p.text(),Align.CENTER);
        }
        c.line(35,490,925,490,.6f,p.line());
        org.mods.gd656killicon.client.profile.ProfileLayout.button(c,theme,p,"Esc  关闭",CLOSE,true,inside(CLOSE,mouseX,mouseY),false);
        org.mods.gd656killicon.client.profile.ProfileLayout.button(c,theme,p,"刷新",REFRESH,true,inside(REFRESH,mouseX,mouseY),false);
        c.fitted("1–6 选择  ·  Enter 呼叫  ·  滚轮翻页  ·  F6 主题",Face.TEXT,11,new Rect(151,497,620,24),p.muted(),Align.CENTER);
    }
    private static int alpha(int color,float value){return Math.round((color>>>24)*value)<<24|(color&0xffffff);}
    private static void wrapped(Canvas c,String value,float size,Rect r,int color){
        String rest=value==null?"":value;int rows=Math.max(1,(int)(r.h()/(size+5)));
        for(int row=0;row<rows&&!rest.isEmpty();row++){int end=0;while(end<rest.length()){int next=rest.offsetByCodePoints(end,1);if(c.textWidth(rest.substring(0,next),Face.TEXT,size)>r.w())break;end=next;}if(end==0)end=rest.offsetByCodePoints(0,1);String line=rest.substring(0,end);if(row==rows-1&&end<rest.length())line=rest;c.fitted(line,Face.TEXT,size,new Rect(r.x(),r.y()+row*(size+5),r.w(),size+5),color,Align.LEFT);rest=rest.substring(end);}
    }
}
