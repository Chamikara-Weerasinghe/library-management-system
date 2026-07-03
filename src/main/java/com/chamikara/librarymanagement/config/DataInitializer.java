package com.chamikara.librarymanagement.config;

import com.chamikara.librarymanagement.entity.*;
import com.chamikara.librarymanagement.enums.*;
import com.chamikara.librarymanagement.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final LoanRepository loanRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           CategoryRepository categoryRepository,
                           BookRepository bookRepository,
                           MemberRepository memberRepository,
                           LoanRepository loanRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.loanRepository = loanRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() == 0) {
            createAdminUser();
        }
        if (categoryRepository.count() == 0) {
            seedCategoriesAndBooks();
        }
        if (memberRepository.count() == 0) {
            seedMembersAndLoans();
        }
    }

    private void createAdminUser() {
        User admin = new User();
        admin.setFullName("System Administrator");
        admin.setEmail("admin@library.com");
        admin.setPassword(passwordEncoder.encode("Admin@123"));
        admin.setRole(UserRole.ADMIN);
        admin.setEnabled(true);
        userRepository.save(admin);
    }

    private void seedCategoriesAndBooks() {
        Category fiction = createCategory("Fiction", "Novels and fictional literature");
        Category science = createCategory("Science", "Scientific books and research");
        Category history = createCategory("History", "Historical accounts and biographies");
        Category technology = createCategory("Technology", "Programming and IT books");
        Category children = createCategory("Children", "Books for young readers");
        Category philosophy = createCategory("Philosophy", "Philosophical works and ethics");

        createBook("To Kill a Mockingbird", "978-0061120084", "Harper Lee", "HarperCollins", 1960, fiction, 5, 5, "A-101", "A classic novel about racial injustice");
        createBook("1984", "978-0451524935", "George Orwell", "Signet Classic", 1949, fiction, 4, 4, "A-102", "Dystopian social science fiction");
        createBook("A Brief History of Time", "978-0553380163", "Stephen Hawking", "Bantam", 1988, science, 3, 3, "B-201", "Cosmology for general readers");
        createBook("Sapiens", "978-0062316097", "Yuval Noah Harari", "Harper", 2011, history, 4, 4, "C-301", "A brief history of humankind");
        createBook("Clean Code", "978-0132350884", "Robert C. Martin", "Prentice Hall", 2008, technology, 6, 6, "D-401", "A handbook of agile software craftsmanship");
        createBook("The Pragmatic Programmer", "978-0201616224", "Andrew Hunt", "Addison-Wesley", 1999, technology, 3, 3, "D-402", "Your journey to mastery");
        createBook("Charlotte's Web", "978-0064400558", "E.B. White", "HarperCollins", 1952, children, 5, 5, "E-501", "A story of friendship between a pig and a spider");
        createBook("The Republic", "978-0140449140", "Plato", "Penguin Classics", -380, philosophy, 2, 2, "F-601", "Foundational work of Western philosophy");
        createBook("The Alchemist", "978-0062315007", "Paulo Coelho", "HarperOne", 1988, fiction, 4, 4, "A-103", "A fable about following your dream");
        createBook("Introduction to Algorithms", "978-0262046305", "Thomas H. Cormen", "MIT Press", 2022, technology, 2, 2, "D-403", "Comprehensive algorithms textbook");
    }

    private void seedMembersAndLoans() {
        Member m1 = createMember("MEM-00001", "John Smith", "john.smith@email.com", "+94771234567", "123 Main Street, Colombo", LocalDate.of(2023, 1, 15), MemberStatus.ACTIVE);
        Member m2 = createMember("MEM-00002", "Sarah Johnson", "sarah.j@email.com", "+94772345678", "45 Lake Road, Kandy", LocalDate.of(2023, 3, 20), MemberStatus.ACTIVE);
        Member m3 = createMember("MEM-00003", "Michael Chen", "michael.chen@email.com", "+94773456789", "78 Park Avenue, Galle", LocalDate.of(2023, 6, 10), MemberStatus.ACTIVE);
        Member m4 = createMember("MEM-00004", "Emily Davis", "emily.davis@email.com", "+94774567890", "22 Hill Street, Negombo", LocalDate.of(2024, 2, 5), MemberStatus.ACTIVE);
        Member m5 = createMember("MEM-00005", "David Wilson", "david.w@email.com", "+94775678901", "90 Ocean Drive, Matara", LocalDate.of(2024, 5, 18), MemberStatus.INACTIVE);
        Member m6 = createMember("MEM-00006", "Priya Fernando", "priya.f@email.com", "+94776789012", "15 Temple Road, Anuradhapura", LocalDate.of(2024, 8, 22), MemberStatus.ACTIVE);

        Book book1 = bookRepository.findByIsbn("978-0061120084").orElseThrow();
        Book book2 = bookRepository.findByIsbn("978-0451524935").orElseThrow();
        Book book3 = bookRepository.findByIsbn("978-0132350884").orElseThrow();
        Book book4 = bookRepository.findByIsbn("978-0062316097").orElseThrow();

        createLoan(book1, m1, LocalDate.now().minusDays(20), LocalDate.now().minusDays(6), null, LoanStatus.OVERDUE);
        book1.setAvailableCopies(book1.getAvailableCopies() - 1);
        book1.updateStatus();
        bookRepository.save(book1);

        createLoan(book2, m2, LocalDate.now().minusDays(5), LocalDate.now().plusDays(9), null, LoanStatus.BORROWED);
        book2.setAvailableCopies(book2.getAvailableCopies() - 1);
        book2.updateStatus();
        bookRepository.save(book2);

        createLoan(book3, m3, LocalDate.now().minusDays(30), LocalDate.now().minusDays(16), LocalDate.now().minusDays(14), LoanStatus.RETURNED);
        book3.setAvailableCopies(book3.getAvailableCopies());
        book3.updateStatus();

        createLoan(book4, m4, LocalDate.now().minusDays(10), LocalDate.now().plusDays(4), null, LoanStatus.BORROWED);
        book4.setAvailableCopies(book4.getAvailableCopies() - 1);
        book4.updateStatus();
        bookRepository.save(book4);
    }

    private Category createCategory(String name, String description) {
        Category category = new Category();
        category.setName(name);
        category.setDescription(description);
        return categoryRepository.save(category);
    }

    private void createBook(String title, String isbn, String author, String publisher,
                            int year, Category category, int total, int available,
                            String shelf, String description) {
        Book book = new Book();
        book.setTitle(title);
        book.setIsbn(isbn);
        book.setAuthor(author);
        book.setPublisher(publisher);
        book.setPublishedYear(year);
        book.setCategory(category);
        book.setTotalCopies(total);
        book.setAvailableCopies(available);
        book.setShelfLocation(shelf);
        book.setDescription(description);
        book.setStatus(available > 0 ? BookStatus.AVAILABLE : BookStatus.UNAVAILABLE);
        bookRepository.save(book);
    }

    private Member createMember(String number, String name, String email, String phone,
                                String address, LocalDate joined, MemberStatus status) {
        Member member = new Member();
        member.setMembershipNumber(number);
        member.setFullName(name);
        member.setEmail(email);
        member.setPhoneNumber(phone);
        member.setAddress(address);
        member.setJoinedDate(joined);
        member.setStatus(status);
        return memberRepository.save(member);
    }

    private void createLoan(Book book, Member member, LocalDate borrowed, LocalDate due,
                            LocalDate returned, LoanStatus status) {
        Loan loan = new Loan();
        loan.setBook(book);
        loan.setMember(member);
        loan.setBorrowedDate(borrowed);
        loan.setDueDate(due);
        loan.setReturnedDate(returned);
        loan.setStatus(status);
        if (status == LoanStatus.RETURNED && returned != null && returned.isAfter(due)) {
            long days = java.time.temporal.ChronoUnit.DAYS.between(due, returned);
            loan.setFineAmount(new BigDecimal("50.00").multiply(BigDecimal.valueOf(days)));
        } else if (status == LoanStatus.OVERDUE) {
            long days = java.time.temporal.ChronoUnit.DAYS.between(due, LocalDate.now());
            loan.setFineAmount(new BigDecimal("50.00").multiply(BigDecimal.valueOf(days)));
        } else {
            loan.setFineAmount(BigDecimal.ZERO);
        }
        loanRepository.save(loan);
    }
}
