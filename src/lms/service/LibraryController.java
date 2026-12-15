package lms.service;

import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Magazine;
import lms.model.Member;
import lms.exception.ItemNotAvailableException;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

public class LibraryController{

    private final Library library;

    // Constructor that take Library
    public LibraryController(Library library){
        this.library = library;
    }

    // Add a new item
    public void addItem(String type, String id, String title, String detail){
        if (type == null || type.trim().isEmpty()){
            throw new IllegalArgumentException("Please select  the correct item type");
        }

        if (id == null || id.trim().isEmpty()){
            throw new IllegalArgumentException("ID cannot be empty");
        }

        if (title == null || title.trim().isEmpty()){
            throw new IllegalArgumentException("Title cannot be empty");
        }

        if (detail == null || detail.trim().isEmpty()){
            throw new IllegalArgumentException("Detail cannot be empty");
        }

        id = id.trim();
        title = title.trim();
        detail = detail.trim();

        // Check duplicate ID
        if (library.hasItem(id)){
            throw new IllegalArgumentException("The item with ID you put '" + id + "' already exists");
        }

        LibraryItem item;

        switch (type){

            case "Book":
                item = new Book(id, title, detail);
                break;

            case "DVD":
                try {
                    int duration = Integer.parseInt(detail);
                    item = new DVD(id, title, duration);

                }
                catch (NumberFormatException e){
                    throw new IllegalArgumentException("Duration must be a whole number");
                }
                break;

            case "Magazine":
                try {
                    int issueNumber = Integer.parseInt(detail);
                    item = new Magazine(
                            id,
                            title,
                            String.valueOf(issueNumber)
                    );

                }
                catch (NumberFormatException e){
                    throw new IllegalArgumentException("Duration must be a whole number");
                }
                break;

            default:
                throw new IllegalArgumentException("Invalid item type");
        }

        library.addItem(item);
    }

    // Borrow  item
    public void borrow(String itemId, String memberId) throws ItemNotAvailableException{
        library.borrowItem(itemId, memberId);
    }

    // Return  item
    public void giveBack(String itemId) throws ItemNotAvailableException{
        library.returnItem(itemId);
    }

    // Get all items
    public List<LibraryItem> getItems(){
        return library.getItems();
    }

    // Get all members
    public List<Member> getMembers(){
        return library.getMembers();
    }
}
