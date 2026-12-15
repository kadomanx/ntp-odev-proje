package com.milyoner.model;

import java.util.Objects;

/**
 * Yarışma sorusu kategorisini temsil eden model sınıfı.
 */
public class Kategori {

    private int id;
    private String ad;

    public Kategori() {
    }

    public Kategori(String ad) {
        this.ad = ad;
    }

    public Kategori(int id, String ad) {
        this.id = id;
        this.ad = ad;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    @Override
    public String toString() {
        return ad != null ? ad : "";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Kategori other)) {
            return false;
        }
        if (this.id > 0 && other.id > 0) {
            return this.id == other.id;
        }
        return Objects.equals(this.ad, other.ad);
    }

    @Override
    public int hashCode() {
        return id > 0 ? Integer.hashCode(id) : Objects.hashCode(ad);
    }
}
