import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;

import java.time.LocalDate;
import java.time.DateTimeException;
import java.util.ArrayList;

public class FileManager {

    private final Path dataDirectory;

    private final Path memberFile;
    private final Path bookFile;
    private final Path loanFile;
    private final Path sequenceFile;

    private static final String MEMBER_HEADER =
            "memberId,name,phoneNumber";

    private static final String BOOK_HEADER =
            "bookId,title,author,publisher,totalQuantity,borrowedQuantity";

    private static final String LOAN_HEADER =
            "loanId,memberId,bookId,loanDate,dueDate,returnDate,lost";


    // ========================================
    // 생성자
    // ========================================

    public FileManager() {
        this("data");
    }

    public FileManager(String directory) {

        dataDirectory = Paths.get(directory);

        memberFile = dataDirectory.resolve("members.csv");
        bookFile = dataDirectory.resolve("books.csv");
        loanFile = dataDirectory.resolve("loans.csv");
        sequenceFile = dataDirectory.resolve("sequence.txt");
    }


    // ========================================
    // 전체 데이터 저장
    // ========================================

    public void save(LibraryManager manager) throws IOException {

        // 회원 데이터
        ArrayList<String> memberRows = new ArrayList<>();
        memberRows.add(MEMBER_HEADER);

        for (Member member : manager.getMembers()) {

            memberRows.add(
                    member.getMemberId() + ","
                            + csvText(member.getName()) + ","
                            + csvText(member.getPhoneNumber())
            );
        }

        // 도서 데이터
        ArrayList<String> bookRows = new ArrayList<>();
        bookRows.add(BOOK_HEADER);

        for (Book book : manager.getBooks()) {

            bookRows.add(
                    book.getBookId() + ","
                            + csvText(book.getTitle()) + ","
                            + csvText(book.getAuthor()) + ","
                            + csvText(book.getPublisher()) + ","
                            + book.getTotalQuantity() + ","
                            + book.getBorrowedQuantity()
            );
        }

        // 대여 데이터
        ArrayList<String> loanRows = new ArrayList<>();
        loanRows.add(LOAN_HEADER);

        for (Loan loan : manager.getLoans()) {

            String returnDate = "";

            if (loan.getReturnDate() != null) {
                returnDate = loan.getReturnDate().toString();
            }

            loanRows.add(
                    loan.getLoanId() + ","
                            + loan.getMemberId() + ","
                            + loan.getBookId() + ","
                            + loan.getLoanDate() + ","
                            + loan.getDueDate() + ","
                            + returnDate + ","
                            + loan.isLost()
            );
        }

        // 자동 증가 번호
        ArrayList<String> sequenceRows = new ArrayList<>();

        sequenceRows.add(
                manager.getNextMemberId() + ","
                        + manager.getNextBookId() + ","
                        + manager.getNextLoanId()
        );

        // 폴더가 없으면 생성
        Files.createDirectories(dataDirectory);

        // 파일 저장
        writeRows(memberFile, memberRows);
        writeRows(bookFile, bookRows);
        writeRows(loanFile, loanRows);
        writeRows(sequenceFile, sequenceRows);
    }


    // ========================================
    // 전체 데이터 불러오기
    // ========================================

    public void load(LibraryManager manager) throws IOException {

        // 최초 실행: 저장 파일이 모두 없는 경우
        if (Files.notExists(memberFile)
                && Files.notExists(bookFile)
                && Files.notExists(loanFile)
                && Files.notExists(sequenceFile)) {

            return;
        }

        // 일부 파일만 없으면 데이터 손상으로 판단
        if (!Files.isRegularFile(memberFile)
                || !Files.isRegularFile(bookFile)
                || !Files.isRegularFile(loanFile)
                || !Files.isRegularFile(sequenceFile)) {

            throw new IOException(
                    "저장 파일이 일부 누락되었습니다.");
        }

        try {

            ArrayList<Member> members = loadMembers();
            ArrayList<Book> books = loadBooks();
            ArrayList<Loan> loans = loadLoans();

            ArrayList<String[]> sequences =
                    readRows(sequenceFile, null, 3);

            if (sequences.size() != 1) {
                throw new IOException(
                        "자동 증가 번호 파일의 형식이 잘못되었습니다.");
            }

            String[] sequence = sequences.get(0);

            int nextMemberId = Integer.parseInt(sequence[0]);
            int nextBookId = Integer.parseInt(sequence[1]);
            int nextLoanId = Integer.parseInt(sequence[2]);

            manager.restoreData(
                    members,
                    books,
                    loans,
                    nextMemberId,
                    nextBookId,
                    nextLoanId
            );

        } catch (IllegalArgumentException | DateTimeException e) {

            throw new IOException(
                    "저장된 데이터의 형식이 잘못되었습니다: "
                            + e.getMessage(), e);
        }
    }


    // ========================================
    // 회원 데이터 불러오기
    // ========================================

    private ArrayList<Member> loadMembers() throws IOException {

        ArrayList<Member> members = new ArrayList<>();

        for (String[] data : readRows(memberFile, MEMBER_HEADER, 3)) {

            int memberId = Integer.parseInt(data[0]);
            String name = csvText(data[1]);
            String phoneNumber = csvText(data[2]);

            members.add(new Member(memberId, name, phoneNumber));
        }

        return members;
    }


    // ========================================
    // 도서 데이터 불러오기
    // ========================================

    private ArrayList<Book> loadBooks() throws IOException {

        ArrayList<Book> books = new ArrayList<>();

        for (String[] data : readRows(bookFile, BOOK_HEADER, 6)) {

            int bookId = Integer.parseInt(data[0]);
            String title = csvText(data[1]);
            String author = csvText(data[2]);
            String publisher = csvText(data[3]);
            int totalQuantity = Integer.parseInt(data[4]);
            int borrowedQuantity = Integer.parseInt(data[5]);

            books.add(new Book(
                    bookId,
                    title,
                    author,
                    publisher,
                    totalQuantity,
                    borrowedQuantity
            ));
        }

        return books;
    }


    // ========================================
    // 대여 기록 불러오기
    // ========================================

    private ArrayList<Loan> loadLoans() throws IOException {

        ArrayList<Loan> loans = new ArrayList<>();

        for (String[] data : readRows(loanFile, LOAN_HEADER, 7)) {

            int loanId = Integer.parseInt(data[0]);
            int memberId = Integer.parseInt(data[1]);
            int bookId = Integer.parseInt(data[2]);

            LocalDate loanDate = LocalDate.parse(data[3]);
            LocalDate dueDate = LocalDate.parse(data[4]);

            LocalDate returnDate = null;

            if (!data[5].isEmpty()) {
                returnDate = LocalDate.parse(data[5]);
            }

            if (!data[6].equals("true")
                    && !data[6].equals("false")) {

                throw new IOException(
                        "유실 여부 데이터가 잘못되었습니다.");
            }

            boolean lost = Boolean.parseBoolean(data[6]);

            loans.add(new Loan(
                    loanId,
                    memberId,
                    bookId,
                    loanDate,
                    dueDate,
                    returnDate,
                    lost
            ));
        }

        return loans;
    }


    // ========================================
    // 공통 파일 쓰기
    // ========================================

    private void writeRows(Path file,
                           ArrayList<String> rows) throws IOException {

        try (BufferedWriter writer = Files.newBufferedWriter(
                file, StandardCharsets.UTF_8)) {

            for (String row : rows) {

                writer.write(row);
                writer.newLine();
            }
        }
    }


    // ========================================
    // 공통 파일 읽기
    // ========================================

    private ArrayList<String[]> readRows(
            Path file, String header, int columnCount)
            throws IOException {

        ArrayList<String[]> rows = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(
                file, StandardCharsets.UTF_8)) {

            if (header != null) {
                String firstLine = reader.readLine();

                if (!header.equals(firstLine)) {
                    throw new IOException(
                            file + " 파일의 헤더가 잘못되었습니다.");
                }
            }

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] data = line.split(",", -1);

                if (data.length != columnCount) {
                    throw new IOException(
                            file + " 파일의 데이터 형식이 잘못되었습니다.");
                }

                rows.add(data);
            }
        }

        return rows;
    }


    // ========================================
    // CSV 문자열 검증
    // ========================================

    private String csvText(String value) throws IOException {

        if (value == null || value.trim().isEmpty()
                || value.contains(",")
                || value.contains("\"")
                || value.contains("\n")
                || value.contains("\r")) {

            throw new IOException(
                    "CSV에 저장할 수 없는 문자열이 포함되어 있습니다.");
        }

        return value;
    }
}