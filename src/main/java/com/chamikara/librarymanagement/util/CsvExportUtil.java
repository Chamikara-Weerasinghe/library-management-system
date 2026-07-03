package com.chamikara.librarymanagement.util;

import com.chamikara.librarymanagement.entity.Book;
import com.chamikara.librarymanagement.entity.Loan;
import com.chamikara.librarymanagement.entity.Member;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class CsvExportUtil {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private CsvExportUtil() {
    }

    public static void exportBooks(List<Book> books, HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=books.csv");
        PrintWriter writer = response.getWriter();
        writer.println("ID,Title,ISBN,Author,Publisher,Year,Category,Total Copies,Available Copies,Shelf,Status");
        for (Book book : books) {
            writer.printf("%d,\"%s\",\"%s\",\"%s\",\"%s\",%d,\"%s\",%d,%d,\"%s\",%s%n",
                    book.getId(), escape(book.getTitle()), book.getIsbn(), escape(book.getAuthor()),
                    escape(book.getPublisher()), book.getPublishedYear() != null ? book.getPublishedYear() : "",
                    book.getCategory().getName(), book.getTotalCopies(), book.getAvailableCopies(),
                    escape(book.getShelfLocation()), book.getStatus());
        }
        writer.flush();
    }

    public static void exportMembers(List<Member> members, HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=members.csv");
        PrintWriter writer = response.getWriter();
        writer.println("ID,Membership Number,Full Name,Email,Phone,Address,Joined Date,Status");
        for (Member member : members) {
            writer.printf("%d,\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",%s,%s%n",
                    member.getId(), member.getMembershipNumber(), escape(member.getFullName()),
                    member.getEmail(), member.getPhoneNumber(), escape(member.getAddress()),
                    member.getJoinedDate().format(DATE_FORMAT), member.getStatus());
        }
        writer.flush();
    }

    public static void exportLoans(List<Loan> loans, HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=loans.csv");
        PrintWriter writer = response.getWriter();
        writer.println("ID,Book,ISBN,Member,Membership Number,Borrowed Date,Due Date,Returned Date,Status,Fine");
        for (Loan loan : loans) {
            writer.printf("%d,\"%s\",\"%s\",\"%s\",\"%s\",%s,%s,%s,%s,%s%n",
                    loan.getId(), escape(loan.getBook().getTitle()), loan.getBook().getIsbn(),
                    escape(loan.getMember().getFullName()), loan.getMember().getMembershipNumber(),
                    loan.getBorrowedDate().format(DATE_FORMAT), loan.getDueDate().format(DATE_FORMAT),
                    loan.getReturnedDate() != null ? loan.getReturnedDate().format(DATE_FORMAT) : "",
                    loan.getStatus(), loan.getFineAmount());
        }
        writer.flush();
    }

    public static void exportOverdueLoans(List<Loan> loans, HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=overdue-loans.csv");
        PrintWriter writer = response.getWriter();
        writer.println("ID,Book,Member,Phone,Borrowed Date,Due Date,Overdue Days,Fine");
        for (Loan loan : loans) {
            writer.printf("%d,\"%s\",\"%s\",\"%s\",%s,%s,%d,%s%n",
                    loan.getId(), escape(loan.getBook().getTitle()),
                    escape(loan.getMember().getFullName()), loan.getMember().getPhoneNumber(),
                    loan.getBorrowedDate().format(DATE_FORMAT), loan.getDueDate().format(DATE_FORMAT),
                    loan.getOverdueDays(), LoanConstants.calculateFine(loan.getDueDate(), LocalDate.now()));
        }
        writer.flush();
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\"", "\"\"");
    }
}
