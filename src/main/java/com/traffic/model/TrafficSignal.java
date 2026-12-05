package com.traffic.model;

/**
 * Traffic signal at a junction.
 * States: RED | YELLOW | GREEN
 */
public class TrafficSignal {
    private int     signalId;
    private int     junctionId;
    private String  junctionName;
    private int     redTime;
    private int     yellowTime;
    private int     greenTime;
    private String  currentState;
    private boolean isOverride;

    public TrafficSignal() {
        this.redTime      = 30;
        this.yellowTime   = 5;
        this.greenTime    = 25;
        this.currentState = "RED";
        this.isOverride   = false;
    }

    public TrafficSignal(int signalId, int junctionId, int red, int yellow, int green,
                         String state, boolean override) {
        this.signalId     = signalId;
        this.junctionId   = junctionId;
        this.redTime      = red;
        this.yellowTime   = yellow;
        this.greenTime    = green;
        this.currentState = state;
        this.isOverride   = override;
    }

    // ── Getters & Setters ────────────────────────────────────
    public int     getSignalId()                   { return signalId; }
    public void    setSignalId(int id)             { this.signalId = id; }
    public int     getJunctionId()                 { return junctionId; }
    public void    setJunctionId(int j)            { this.junctionId = j; }
    public String  getJunctionName()               { return junctionName; }
    public void    setJunctionName(String n)       { this.junctionName = n; }
    public int     getRedTime()                    { return redTime; }
    public void    setRedTime(int t)               { this.redTime = t; }
    public int     getYellowTime()                 { return yellowTime; }
    public void    setYellowTime(int t)            { this.yellowTime = t; }
    public int     getGreenTime()                  { return greenTime; }
    public void    setGreenTime(int t)             { this.greenTime = t; }
    public String  getCurrentState()               { return currentState; }
    public void    setCurrentState(String s)       { this.currentState = s; }
    public boolean isOverride()                    { return isOverride; }
    public void    setOverride(boolean o)          { this.isOverride = o; }
}
