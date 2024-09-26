package model;

public class Book  {
    private String bookName;
    private String authors;
    private int numCopies;
    private int price;
    private int soldCopies;

    public Book(String bookName, String authors, int numCopies, int price, int soldCopies) {
        this.bookName = bookName;
        this.authors = authors;
        this.numCopies = numCopies;
        this.price = price;
        this.soldCopies = soldCopies;
    }

    public Book() {

    }

    public String getBookName() {
        return bookName;
    }

    public String getAuthor() {
        return authors;
    }

    public int getNumCopies() {
        return numCopies;
    }

    public int getPrice() {
        return price;
    }

    public int getSoldCopies() {
        return soldCopies;
    }

    public void setBookName(String bookName) {
        this.bookName = bookName;
    }

    public void setAuthor(String authors) {
        this.authors = authors;
    }

    public void setNumCopies(int numCopies) {
        this.numCopies = numCopies;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public void setSoldCopies(int soldCopies) {
        this.soldCopies = soldCopies;
    }
}
