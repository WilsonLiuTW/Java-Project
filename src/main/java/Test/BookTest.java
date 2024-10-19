package Test;
import model.Book;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class BookTest {

    private Book book;

    @BeforeEach
    void setUp() {
        book = new Book("Test Book", "Test Author", 10, 50, 5);
    }

    @Test
    void testGetBookName() {
        assertEquals("Test Book", book.getBookName(), "Book name should match the constructor input");
    }

    @Test
    void testGetAuthor() {
        assertEquals("Test Author", book.getAuthor(), "Author should match the constructor input");
    }

    @Test
    void testGetNumCopies() {
        assertEquals(10, book.getNumCopies(), "Number of copies should match the constructor input");
    }

    @Test
    void testGetPrice() {
        assertEquals(50, book.getPrice(), "Price should match the constructor input");
    }

    @Test
    void testGetSoldCopies() {
        assertEquals(5, book.getSoldCopies(), "Sold copies should match the constructor input");
    }

    @Test
    void testSetNumCopies() {
        book.setNumCopies(15);
        assertEquals(15, book.getNumCopies(), "Number of copies should be updated after setter is called");
    }

    @Test
    void testSetSoldCopies() {
        book.setSoldCopies(10);
        assertEquals(10, book.getSoldCopies(), "Sold copies should be updated after setter is called");
    }
}