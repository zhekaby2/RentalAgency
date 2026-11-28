package model;

public class Owner {
    private int id;
    private String fullName;
    private String phone;

    // Пустой конструктор для некоторых библиотек и маппинга
    public Owner() {
    }

    public Owner(int id, String fullName, String phone) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
    }

    // Геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    @Override
    public String toString() {
        return "Owner{id=" + id + ", fullName='" + fullName + "', phone='" + phone + "'}";
    }
}