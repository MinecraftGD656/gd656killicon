package org.mods.gd656killicon.client.profile;

import java.util.List;
import org.mods.gd656killicon.profile.avatar.AvatarStore.Entry;
import org.mods.gd656killicon.client.gui.theme.*;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.Rect;

/** Shares the actual three-theme menu typography, rules and palette with the profile page. */
public final class AvatarLayout {
    public interface Canvas extends BattlefieldDeploymentLayout.Canvas {void avatar(Rect box);}
    public static final Rect URL=new Rect(336,137,560,27),REASON=new Rect(488,291,408,27);
    public static String state(Entry entry){if(entry==null)return "读取审核状态";return switch(entry.state()){case "PENDING"->"等待审核";case "APPROVED"->"审核通过";case "REJECTED"->"申请已退回";case "REVOKED"->"头像已撤销";default->"皮肤头像";};}
    public static String label(Entry entry){return entry.label().isBlank()?entry.account():entry.label();}
    public static void render(Canvas c,Theme theme,BattlefieldUiTheme.Palette p,boolean review,Entry self,Entry selected,List<Entry> entries,int page,int pages,String message,boolean draft){
        c.rect(16,5,928,432,p.background());c.text(review?"头像审核":"自定义头像",theme==Theme.BF1?Face.LIGHT:Face.HEADING,28,32,17,p.accent(),Align.LEFT);c.line(32,59,928,59,.6f,p.line());c.line(304,80,304,400,.6f,p.line());
        if(!review){
            c.avatar(new Rect(72,94,192,192));c.fitted(draft?"提交预览":"当前公开头像",Face.TEXT,11,new Rect(48,301,232,20),p.muted(),Align.CENTER);
            c.fitted(state(self),Face.HEADING,22,new Rect(48,327,232,32),p.accent(),Align.CENTER);
            c.text("图片直链",Face.HEADING,17,336,91,p.text(),Align.LEFT);
            c.text("自行上传至图床后，粘贴 HTTPS 图片链接",Face.TEXT,11,336,117,p.muted(),Align.LEFT);
            c.text("PNG / JPEG · 最大 512 × 512 · 256 KiB",Face.TEXT,11,336,179,p.muted(),Align.LEFT);
            c.text("先预览，再提交审核",Face.HEADING,17,336,247,p.text(),Align.LEFT);
            c.text("审核通过后公开显示，待审时保留原头像。",Face.TEXT,12,336,275,p.text(),Align.LEFT);
            c.text("替换链接中的图片内容后，请重新提交审核。",Face.TEXT,12,336,297,p.text(),Align.LEFT);
            if(self!=null&&!self.reason().isEmpty())c.fitted("审核意见："+self.reason(),Face.TEXT,12,new Rect(336,320,560,22),p.accent(),Align.LEFT);
        }else{
            c.text("待审优先 / 已批准",Face.TEXT,11,32,76,p.muted(),Align.LEFT);
            if(entries.isEmpty())c.text("当前没有待审或已批准头像",Face.TEXT,12,44,124,p.text(),Align.LEFT);
            for(int i=0;i<entries.size();i++){Entry entry=entries.get(i);float y=99+i*43;boolean active=selected!=null&&selected.id().equals(entry.id());c.rect(32,y,252,40,active?p.selection():p.panel());c.fitted(label(entry),Face.TEXT,13,new Rect(44,y+2,228,20),active?p.onSelection():p.text(),Align.LEFT);c.text(state(entry),Face.TEXT,9,44,y+25,active?p.onSelection():p.muted(),Align.LEFT);}
            c.text((Math.max(0,page)+1)+" / "+Math.max(1,pages),Face.NUMBER,12,158,377,p.muted(),Align.CENTER);
            if(selected!=null){c.avatar(new Rect(336,185,128,128));c.fitted(label(selected),Face.HEADING,21,new Rect(336,78,560,29),p.accent(),Align.LEFT);c.fitted("账号 "+selected.account()+"  ·  "+state(selected),Face.TEXT,10,new Rect(336,109,560,18),p.muted(),Align.LEFT);c.text("提交直链 · 可选中复制",Face.TEXT,10,336,126,p.muted(),Align.LEFT);c.text("从图床加载预览",Face.TEXT,11,488,229,p.muted(),Align.LEFT);c.text("退回 / 撤销原因",Face.HEADING,15,488,264,p.text(),Align.LEFT);}
            else c.text("选择一位玩家查看头像申请",Face.HEADING,18,336,105,p.text(),Align.LEFT);
        }
        c.rect(URL.x(),URL.y(),URL.w(),URL.h(),p.panel());c.line(URL.x(),URL.y()+URL.h(),URL.x()+URL.w(),URL.y()+URL.h(),1,p.accent());
        if(review&&selected!=null){c.rect(REASON.x(),REASON.y(),REASON.w(),REASON.h(),p.panel());c.line(REASON.x(),REASON.y()+REASON.h(),REASON.x()+REASON.w(),REASON.y()+REASON.h(),1,p.line());}
        if(!message.isEmpty())c.fitted(message,Face.TEXT,11,new Rect(32,411,896,21),p.text(),Align.LEFT);
    }
    private AvatarLayout() {}
}
