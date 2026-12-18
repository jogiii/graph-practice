package com.practice.designpattern.creational;

import java.io.Serializable;

public final class Singleton implements Serializable, Cloneable {

    private static final long serialVersionUID = 1L;
    private static volatile Singleton instance;

    private static boolean instanceCreated = false;

    //private constructor
    private Singleton() {
        if (instanceCreated) {
            throw new RuntimeException("Use getInstance() method to create");
        }
        instanceCreated = true;
    }

    public static Singleton getInstance(){
        if (instance == null){
            synchronized (Singleton.class){
                if(instance == null)
                {
                    instance = new Singleton();

                }
            }
        }
        return instance;
    }

    protected Object readResolve() {
        return getInstance();
    }

    protected Object clone() throws CloneNotSupportedException {
        throw new CloneNotSupportedException("Cloning of this singleton is not allowed");
    }
}
