package com.pi.entities;

public class user {
    int id;
    String name;
    String email;
    String prenom;

    public user(){}


    public user( String name, String email, String prenom) {
        this.name = name;
        this.email = email;
        this.prenom = prenom;
    }


    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public void setId(int id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return "user{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", prenom=" + prenom +
                '}';
    }
}
