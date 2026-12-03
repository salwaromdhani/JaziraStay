package com.example.jazirastay;

public class User {

    private int id;
    private String email;
    private String pwd, telephone, firstname, lastname;

    // a. Constructeur paramétrique : pour un utilisateur récupéré de la base de données
    public User(int id, String email, String pwd, String telephone,
                String firstname, String lastname) {
        this.id = id;
        this.email = email;
        this.pwd = pwd;
        this.telephone = telephone;
        this.firstname = firstname;
        this.lastname = lastname;
    }

    // b. Constructeur non paramétrique : pour les informations d'un formulaire
    public User() {
    }

    // Getters et setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPwd() { return pwd; }
    public void setPwd(String pwd) { this.pwd = pwd; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getFirstname() { return firstname; }
    public void setFirstname(String firstname) { this.firstname = firstname; }

    public String getLastname() { return lastname; }
    public void setLastname(String lastname) { this.lastname = lastname; }
}