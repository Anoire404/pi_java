package com.pi.entities;

public class user {
    private  int id;
    private  String name;
    private  String email;
    private  String prenom;
    private  int num;
    private  String role;

    public user(){}


    public user( String name, String email, String prenom,int num,String role) {
        this.name = name;
        this.email = email;
        this.prenom = prenom;
        this.num = num;
        this.role = role;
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

    public int getNum() {
        return num;
    }

    public void setNum(int num) {
        this.num = num;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return "user{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", prenom='" + prenom + '\'' +
                ", num=" + num +
                ", role='" + role + '\'' +
                '}';
    }
}
