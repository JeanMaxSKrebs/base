package entities;

import java.io.Serializable;

/**
 * Aparencia e condicao fisica persistentes do sobrevivente.
 * Os dados ficam separados dos sprites para permitir trocar as artes sem
 * alterar o sistema de salvamento.
 */
public class CharacterProfile implements Serializable {
    private static final long serialVersionUID = 1L;

    private int bodyType;
    private int skinTone;
    private int hairStyle;
    private int hairColor;
    private int shirtColor;
    private int pantsColor;

    public CharacterProfile() {
        bodyType = 0;
        skinTone = 0;
        hairStyle = 0;
        hairColor = 0;
        shirtColor = 0;
        pantsColor = 0;
    }

    public CharacterProfile(CharacterProfile other) {
        if (other != null) {
            bodyType = other.bodyType;
            skinTone = other.skinTone;
            hairStyle = other.hairStyle;
            hairColor = other.hairColor;
            shirtColor = other.shirtColor;
            pantsColor = other.pantsColor;
        }
    }

    public int getBodyType() { return bodyType; }
    public int getSkinTone() { return skinTone; }
    public int getHairStyle() { return hairStyle; }
    public int getHairColor() { return hairColor; }
    public int getShirtColor() { return shirtColor; }
    public int getPantsColor() { return pantsColor; }

    public void cycleBodyType(int direction) { bodyType = cycle(bodyType, 3, direction); }
    public void cycleSkinTone(int direction) { skinTone = cycle(skinTone, 6, direction); }
    public void cycleHairStyle(int direction) { hairStyle = cycle(hairStyle, 7, direction); }
    public void cycleHairColor(int direction) { hairColor = cycle(hairColor, 8, direction); }
    public void cycleShirtColor(int direction) { shirtColor = cycle(shirtColor, 8, direction); }
    public void cyclePantsColor(int direction) { pantsColor = cycle(pantsColor, 8, direction); }

    private int cycle(int value, int count, int direction) {
        int next = (value + direction) % count;
        return next < 0 ? next + count : next;
    }

    public String describeBodyType() {
        return new String[] { "Medio", "Esguio", "Robusto" }[bodyType];
    }
}
