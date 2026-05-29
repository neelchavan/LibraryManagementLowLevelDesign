package com.airtribe.library.service;

import com.airtribe.library.entity.Book;
import com.airtribe.library.entity.Branch;
import com.airtribe.library.enums.BookStatus;
import com.airtribe.library.exception.BookNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class BranchService {
    private static final Logger logger = LoggerFactory.getLogger(BranchService.class);
    private Map<String, Branch> branches;

    public BranchService() {
        this.branches = new HashMap<>();
    }

    public void addBranch(Branch branch) {
        if (branch == null) {
            throw new IllegalArgumentException("Branch cannot be null");
        }
        branches.put(branch.getBranchId(), branch);
        logger.info("Branch added: {} ({})", branch.getName(), branch.getBranchId());
    }

    public void removeBranch(String branchId) {
        branches.remove(branchId);
        logger.info("Branch removed: {}", branchId);
    }

    public Optional<Branch> findById(String branchId) {
        return Optional.ofNullable(branches.get(branchId));
    }

    public List<Branch> findAll() {
        return new ArrayList<>(branches.values());
    }

    public void transferBook(String isbn, String fromBranchId, String toBranchId) {
        Branch fromBranch = findById(fromBranchId)
                .orElseThrow(() -> new IllegalArgumentException("Source branch not found: " + fromBranchId));
        Branch toBranch = findById(toBranchId)
                .orElseThrow(() -> new IllegalArgumentException("Destination branch not found: " + toBranchId));

        Book book = fromBranch.getBranchInventory().findByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException("Book with ISBN " + isbn + " not found in source branch"));

        if (book.getStatus() != BookStatus.AVAILABLE) {
            throw new IllegalStateException("Cannot transfer a non-available book");
        }

        // Remove from source branch
        fromBranch.getBranchInventory().delete(isbn);

        // Add to destination branch
        toBranch.getBranchInventory().save(book);

        logger.info("Book {} transferred from branch {} to branch {}", isbn, fromBranchId, toBranchId);
    }
}

