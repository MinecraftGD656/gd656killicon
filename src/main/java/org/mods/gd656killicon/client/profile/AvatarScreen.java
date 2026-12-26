package org.mods.gd656killicon.client.profile;

import java.io.IOException;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.glfw.GLFW;
import org.mods.gd656killicon.client.gui.theme.*;
import org.mods.gd656killicon.profile.avatar.AvatarStore.Entry;
import org.mods.gd656killicon.profile.avatar.AvatarUrl;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.Rect;

/** Independent URL and moderation editor; nickname acknowledgement stays in ProfileScreen. */
public final class AvatarScreen extends Screen {
    private final Screen parent;private final boolean review;
    private EditBox url,reason;private Button previewButton,copyUrl,submit,clear,approve,reject,revoke,admin,previous,next;
    private final List<Button> rows=new ArrayList<>();
    private Entry selected;private UUID selectedId;private String selectionKey="",previewUrl="",previewHash="",issue="";
    private ResourceLocation preview;private long ticket;private boolean loading,closed,initialized;
    public AvatarScreen(Screen parent,boolean review){super(Component.literal(review?"头像审核":"自定义头像"));this.parent=parent;this.review=review;}
    @Override protected void init(){
        String draft=url==null?"":url.getValue(),note=reason==null?"":reason.getValue();closed=false;
        url=new SelectableUrlBox();url.setBordered(false);url.setMaxLength(AvatarUrl.MAX_LENGTH);url.setValue(draft);url.setEditable(!review);addRenderableWidget(url);
        url.setResponder(v->{if(!v.equals(previewUrl)){ticket++;loading=false;releasePreview();previewHash="";}});
        reason=new EditBox(font,492,299,400,16,Component.literal("审核原因"));reason.setBordered(false);reason.setMaxLength(160);reason.setValue(note);reason.visible=review;addRenderableWidget(reason);
        button(840,17,88,28,"返回",this::onClose);
        button(738,17,88,28,"刷新",()->{issue="";if(review)AvatarClient.review(Math.max(0,AvatarClient.page()));else AvatarClient.refresh();});
        admin=button(620,17,104,28,review?"我的头像":"审核列表",()->minecraft.setScreen(new AvatarScreen(parent,!review)));
        previewButton=button(review?488:336,review?189:202,200,26,"加载图片预览",this::preview);
        copyUrl=button(802,164,90,22,"复制链接",()->minecraft.keyboardHandler.setClipboard(url.getValue()));
        submit=button(336,350,180,30,"提交审核",()->act(0,AvatarClient.self(),previewUrl,""));
        clear=button(48,375,232,27,"恢复皮肤头像",()->act(1,AvatarClient.self(),"",""));
        approve=button(336,350,168,30,"批准此图片",()->act(2,selected,previewHash,""));
        reject=button(524,350,168,30,"退回申请",()->act(3,selected,"",reason.getValue()));
        revoke=button(712,350,184,30,"撤销公开头像",()->act(4,selected,"",reason.getValue()));
        previous=button(32,369,72,26,"上一页",()->AvatarClient.review(AvatarClient.page()-1));next=button(212,369,72,26,"下一页",()->AvatarClient.review(AvatarClient.page()+1));
        rows.clear();for(int i=0;i<6;i++){final int row=i;rows.add(button(32,99+i*43,252,40,"",()->{if(row<AvatarClient.reviews().size()){selectedId=AvatarClient.reviews().get(row).id();select();}}));}
        if(review)AvatarClient.review(Math.max(0,AvatarClient.page()));else AvatarClient.refresh();update();
    }
    private void act(int kind,Entry entry,String value,String reason){
        if((kind==0||kind==2)&&(loading||previewHash.isEmpty()||!url.getValue().equals(previewUrl))){issue="请先加载当前链接的图片预览";return;}
        issue="";AvatarClient.act(kind,entry,value,reason);
    }
    private Button button(int x,int y,int w,int h,String text,Runnable action){return addRenderableWidget(new AvatarButton(x,y,w,h,text,action));}
    private final class AvatarButton extends Button {
        AvatarButton(int x,int y,int w,int h,String text,Runnable action){super(x,y,w,h,Component.literal(text),b->action.run(),DEFAULT_NARRATION);}
        @Override public void playDownSound(net.minecraft.client.sounds.SoundManager manager){org.mods.gd656killicon.client.sounds.BattlefieldAudio.play(org.mods.gd656killicon.client.sounds.BattlefieldAudio.Event.UI_SELECT);}
        @Override protected void renderWidget(GuiGraphics g,int mx,int my,float tick){
            if(rows.contains(this)){if(isHoveredOrFocused()){var p=BattlefieldUiTheme.palette();g.fill(getX(),getY(),getX()+width,getY()+1,p.accent());g.fill(getX(),getY()+height-1,getX()+width,getY()+height,p.accent());}return;}
            ProfileLayout.button(new BattlefieldPovOverlay.GameCanvas(g,BattlefieldUiTheme.current()),BattlefieldUiTheme.current(),BattlefieldUiTheme.palette(),getMessage().getString(),new Rect(getX(),getY(),width,height),active,isHoveredOrFocused(),false);
        }
    }
    private void select(){
        var entries=AvatarClient.reviews();selected=entries.stream().filter(e->e.id().equals(selectedId)).findFirst().orElse(entries.isEmpty()?null:entries.get(0));
        selectedId=selected==null?null:selected.id();String key=selected==null?"":selected.id()+":"+selected.revision();
        if(!key.equals(selectionKey)){selectionKey=key;ticket++;loading=false;releasePreview();previewHash=previewUrl="";issue="";reason.setValue("");url.setValue(selected==null?"":selected.pending()==null?selected.url():selected.pending().url());}
        for(int i=0;i<rows.size();i++)if(i<entries.size())rows.get(i).setMessage(Component.literal(AvatarLayout.label(entries.get(i))+" · "+AvatarLayout.state(entries.get(i))));
    }
    private void update(){
        if(review)select();else if(!initialized&&AvatarClient.self()!=null){var self=AvatarClient.self();url.setValue(self.pending()!=null?self.pending().url():self.url());initialized=true;}
        boolean ready=AvatarClient.supported()&&!AvatarClient.busy(),has=selected!=null;
        previewButton.active=ready&&!loading&&!url.getValue().isBlank()&&(!review||has);
        submit.visible=clear.visible=!review;submit.active=ready&&!loading&&!previewHash.isEmpty()&&url.getValue().equals(previewUrl)&&AvatarClient.self()!=null;
        clear.active=ready&&AvatarClient.self()!=null&&(!AvatarClient.self().hash().isEmpty()||AvatarClient.self().pending()!=null);
        admin.visible=AvatarClient.moderator();admin.active=!AvatarClient.busy();url.active=ready;url.setTextColor(BattlefieldUiTheme.palette().text());url.setTextColorUneditable(BattlefieldUiTheme.palette().text());reason.setTextColor(BattlefieldUiTheme.palette().text());
        approve.visible=reject.visible=revoke.visible=review;approve.active=ready&&has&&selected.pending()!=null&&!previewHash.isEmpty()&&previewUrl.equals(url.getValue());reject.active=ready&&has&&selected.pending()!=null&&!reason.getValue().isBlank();revoke.active=ready&&has&&!selected.hash().isEmpty()&&!reason.getValue().isBlank();
        reason.visible=review&&has;reason.active=ready&&has;url.visible=!review||has;previewButton.visible=!review||has;
        copyUrl.visible=url.visible;copyUrl.active=!url.getValue().isBlank();
        previous.visible=next.visible=review;previous.active=ready&&AvatarClient.page()>0;next.active=ready&&AvatarClient.page()+1<AvatarClient.pages();
        for(int i=0;i<rows.size();i++){rows.get(i).visible=review&&i<AvatarClient.reviews().size();rows.get(i).active=ready;}
    }
    private void preview(){
        String address;try{address=AvatarUrl.normalize(url.getValue());}catch(IllegalArgumentException e){issue=e.getMessage();return;}
        url.setValue(address);releasePreview();previewUrl=address;previewHash="";loading=true;issue="正在连接图床";long current=++ticket;
        String pinned=review&&selected!=null&&selected.pending()==null?selected.hash():"";
        AvatarClient.preview(address,pinned,(image,error)->{if(closed||current!=ticket)return;loading=false;if(image==null){issue=error;return;}try{preview=ProfileClient.texture(image.png(),"bf_avatar_review");previewHash=image.hash();issue=review?"预览已加载，批准将锁定这张图片":"预览已加载，可以提交审核";}catch(IOException e){issue=e.getMessage();}});
    }
    private float scale(){return Math.min(width/960f,height/450f);}
    private double[] local(double x,double y){float s=scale();return new double[]{(x-(width-960*s)/2)/s,(y-(height-450*s)/2)/s};}
    @Override public void tick(){url.tick();reason.tick();update();}
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        g.fill(0,0,width,height,0xb0050b10);float s=scale();var point=local(mx,my);g.pose().pushPose();g.pose().translate((width-960*s)/2,(height-450*s)/2,0);g.pose().scale(s,s,1);
        String message=!AvatarClient.supported()?"服务器尚未提供外链头像功能":AvatarClient.busy()?AvatarClient.message():!issue.isEmpty()?issue:AvatarClient.message();
        AvatarLayout.render(new Canvas(g),BattlefieldUiTheme.current(),BattlefieldUiTheme.palette(),review,AvatarClient.self(),selected,AvatarClient.reviews(),AvatarClient.page(),AvatarClient.pages(),message,preview!=null);
        super.render(g,(int)point[0],(int)point[1],partial);g.pose().popPose();
    }
    private final class Canvas extends BattlefieldPovOverlay.GameCanvas implements AvatarLayout.Canvas {
        Canvas(GuiGraphics g){super(g,BattlefieldUiTheme.current());}
        public void avatar(Rect box){if(preview!=null)ProfileClient.drawTexture(g,preview,box);else if(!review)ProfileClient.avatar(g,ProfileClient.self(),box);}
    }
    @Override public boolean mouseClicked(double x,double y,int b){var p=local(x,y);return super.mouseClicked(p[0],p[1],b);}
    @Override public boolean mouseReleased(double x,double y,int b){var p=local(x,y);return super.mouseReleased(p[0],p[1],b);}
    @Override public boolean mouseDragged(double x,double y,int b,double dx,double dy){var p=local(x,y);return super.mouseDragged(p[0],p[1],b,dx/scale(),dy/scale());}
    @Override public boolean mouseScrolled(double x,double y,double amount){var p=local(x,y);return super.mouseScrolled(p[0],p[1],amount);}
    @Override public boolean keyPressed(int key,int scan,int mods){if(key==GLFW.GLFW_KEY_F6){BattlefieldUiTheme.cycle();update();return true;}return super.keyPressed(key,scan,mods);}
    private void releasePreview(){if(preview!=null){minecraft.getTextureManager().release(preview);preview=null;}}
    @Override public void removed(){closed=true;ticket++;loading=false;releasePreview();previewHash="";}
    @Override public void onClose(){minecraft.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
    /** Vanilla EditBox disables copy shortcuts when read-only and has no drag selection. */
    private final class SelectableUrlBox extends EditBox {
        private int anchor;
        SelectableUrlBox(){super(AvatarScreen.this.font,340,145,552,16,Component.literal("HTTPS图片直链"));}
        @Override public boolean canConsumeInput(){return isVisible()&&isFocused();}
        @Override public void onClick(double x,double y){super.onClick(x,y);anchor=getCursorPosition();}
        @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){
            if(button!=0||!isFocused()||!isVisible())return false;
            super.onClick(x,y);setHighlightPos(anchor);return true;
        }
    }
}
