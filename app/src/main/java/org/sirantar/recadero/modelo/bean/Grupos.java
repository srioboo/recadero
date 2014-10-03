package org.sirantar.recadero.modelo.bean;

import java.util.ArrayList;

public class Grupos {

    public final ArrayList<Productos> children = new ArrayList<Productos>();
    public String string;

    public Grupos(String string) {
        this.string = string;
    }

}
