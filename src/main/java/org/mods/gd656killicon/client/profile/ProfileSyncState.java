package org.mods.gd656killicon.client.profile;

/** Independent read and edit outcomes; an edit rejection keeps background profile reads available. */
public final class ProfileSyncState {
    private boolean saving;
    private String readError="",editError="";
    private int savedRevision;
    public void beginSave(){saving=true;editError="";}
    public void receive(boolean editResult,boolean saved,String error){
        if(editResult){saving=false;editError=error;if(saved&&error.isEmpty())savedRevision++;}
        else readError=error;
    }
    public boolean saving(){return saving;}
    public boolean canLeave(){return !saving;}
    public boolean canQuery(){return readError.isEmpty();}
    public int savedRevision(){return savedRevision;}
    public String error(){return editError.isEmpty()?readError:editError;}
    public void refresh(){readError="";editError="";}
    public void dismissEditError(){editError="";}
    public void reset(){saving=false;readError="";editError="";savedRevision=0;}

}
