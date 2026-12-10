import java.util.ArrayList;
import java.util.Scanner;
import java.util.NoSuchElementException;
import java.io.IOException;

public class LibraryUI {

    private final LibraryManager manager;
    private final FileManager fileManager;
    private final Scanner scanner;

    // 저장되지 않은 변경 사항 존재 여부
    private boolean dirty = false;

    public LibraryUI(LibraryManager manager,
                     FileManager fileManager) {

        this.manager = manager;
        this.fileManager = fileManager;
        this.scanner = new Scanner(System.in);
    }


    // ========================================
    // 메인 메뉴
    // ========================================

    public void run() {

        try {
            while (true) {

                System.out.println("\n===== 도서 관리 시스템 =====");
                System.out.println("1. 회원 관리");
                System.out.println("2. 도서 관리");
                System.out.println("3. 도서 대여");
                System.out.println("4. 도서 반납");
                System.out.println("5. 대여 현황 관리");
                System.out.println("0. 프로그램 종료");

                int choice = readInt("메뉴를 선택하세요: ");

                switch (choice) {

                    case 1:
                        memberMenu();
                        break;

                    case 2:
                        bookMenu();
                        break;

                    case 3:
                        borrowBook();
                        break;

                    case 4:
                        returnBook();
                        break;

                    case 5:
                        loanMenu();
                        break;

                    case 0:
                        if (!dirty || saveData()) {
                            System.out.println("프로그램을 종료합니다.");
                            return;
                        }

                        if (confirm("저장하지 못한 데이터가 있습니다. "
                                + "그래도 종료하시겠습니까?")) {
                            return;
                        }
                        break;

                    default:
                        System.out.println("잘못된 메뉴입니다.");
                }
            }

        } catch (NoSuchElementException e) {

            System.out.println("\n입력이 종료되었습니다.");

            if (dirty) {
                saveData();
            }

        } finally {
            scanner.close();
        }
    }


    // ========================================
    // 회원 관리 메뉴
    // ========================================

    private void memberMenu() {

        while (true) {

            System.out.println("\n===== 회원 관리 =====");
            System.out.println("1. 회원 등록");
            System.out.println("2. 회원 검색");
            System.out.println("3. 전체 회원 조회");
            System.out.println("4. 회원 정보 수정");
            System.out.println("5. 회원 탈퇴");
            System.out.println("0. 이전 메뉴");

            int choice = readInt("메뉴를 선택하세요: ");

            switch (choice) {

                case 1:
                    registerMember();
                    break;

                case 2:
                    searchMember();
                    break;

                case 3:
                    printMembers(manager.getMembers());
                    break;

                case 4:
                    updateMember();
                    break;

                case 5:
                    removeMember();
                    break;

                case 0:
                    return;

                default:
                    System.out.println("잘못된 메뉴입니다.");
            }
        }
    }


    // 회원 등록
    private void registerMember() {

        System.out.println("\n===== 회원 등록 =====");

        String name = readText("회원 이름: ");
        String phone = readText("전화번호: ");

        finish(manager.registerMember(name, phone),
                "회원 등록이 완료되었습니다.");
    }


    // 회원 검색
    private void searchMember() {

        System.out.println("\n===== 회원 검색 =====");
        System.out.println("1. 회원 번호 검색");
        System.out.println("2. 회원 이름 검색");
        System.out.println("0. 취소");

        int choice = readInt("검색 방법: ");

        switch (choice) {

            case 1:
                int id = readPositiveInt("회원 번호: ");
                Member member = manager.findMemberById(id);

                if (member == null) {
                    System.out.println("회원을 찾을 수 없습니다.");
                } else {
                    printMember(member);
                }
                break;

            case 2:
                String name = readText("회원 이름: ");
                printMembers(manager.findMembersByName(name));
                break;

            case 0:
                return;

            default:
                System.out.println("잘못된 검색 방법입니다.");
        }
    }


    // 회원 정보 수정
    private void updateMember() {

        System.out.println("\n===== 회원 정보 수정 =====");

        int id = readPositiveInt("회원 번호: ");

        Member member = manager.findMemberById(id);

        if (member == null) {
            System.out.println("등록되지 않은 회원입니다.");
            return;
        }

        printMember(member);

        String name = readText("변경할 이름: ");
        String phone = readText("변경할 전화번호: ");

        finish(manager.updateMember(id, name, phone),
                "회원 정보가 수정되었습니다.");
    }


    // 회원 탈퇴
    private void removeMember() {

        System.out.println("\n===== 회원 탈퇴 =====");

        int id = readPositiveInt("회원 번호: ");

        finish(manager.removeMember(id),
                "회원 탈퇴가 완료되었습니다.");
    }


    // 회원 한 명 출력
    private void printMember(Member member) {

        System.out.println("----------------------------");
        System.out.println("회원 번호: " + member.getMemberId());
        System.out.println("이름: " + member.getName());
        System.out.println("전화번호: " + member.getPhoneNumber());

        if (manager.hasBorrowedBooks(member.getMemberId())) {
            System.out.println("대여 상태: 대여 중인 도서 있음");
        } else {
            System.out.println("대여 상태: 대여 중인 도서 없음");
        }
    }


    // 회원 목록 출력
    private void printMembers(ArrayList<Member> members) {

        if (members.isEmpty()) {
            System.out.println("조회된 회원이 없습니다.");
            return;
        }

        for (Member member : members) {
            printMember(member);
        }

        System.out.println("총 " + members.size() + "명");
    }


    // ========================================
    // 도서 관리 메뉴
    // ========================================

    private void bookMenu() {

        while (true) {

            System.out.println("\n===== 도서 관리 =====");
            System.out.println("1. 도서 등록");
            System.out.println("2. 도서 검색");
            System.out.println("3. 전체 도서 조회");
            System.out.println("4. 도서 정보 수정");
            System.out.println("5. 재고 증가");
            System.out.println("6. 재고 감소");
            System.out.println("7. 도서 삭제");
            System.out.println("0. 이전 메뉴");

            int choice = readInt("메뉴를 선택하세요: ");

            switch (choice) {

                case 1:
                    registerBook();
                    break;

                case 2:
                    searchBook();
                    break;

                case 3:
                    printBooks(manager.getBooks());
                    break;

                case 4:
                    updateBook();
                    break;

                case 5:
                    addQuantity();
                    break;

                case 6:
                    removeQuantity();
                    break;

                case 7:
                    removeBook();
                    break;

                case 0:
                    return;

                default:
                    System.out.println("잘못된 메뉴입니다.");
            }
        }
    }


    // 도서 등록
    private void registerBook() {

        System.out.println("\n===== 도서 등록 =====");

        String title = readText("제목: ");
        String author = readText("저자: ");
        String publisher = readText("출판사: ");
        int quantity = readPositiveInt("등록 수량: ");

        String result = manager.registerBook(
                title, author, publisher, quantity);

        // 동일 도서가 존재하는 경우
        if (result.startsWith("이미 등록된 도서입니다.")) {

            System.out.println(result);

            int choice = readChoice();

            if (choice == 1) {

                Book existing = manager.findSameBook(
                        title, author, publisher);

                if (existing == null) {
                    System.out.println("기존 도서를 찾을 수 없습니다.");
                    return;
                }

                finish(manager.addBookQuantity(
                                existing.getBookId(), quantity),
                        "재고 증가가 완료되었습니다.");

            } else {
                System.out.println("도서 등록이 취소되었습니다.");
            }

            return;
        }

        finish(result, "도서 등록이 완료되었습니다.");
    }


    // 도서 검색
    private void searchBook() {

        System.out.println("\n===== 도서 검색 =====");
        System.out.println("1. 도서 번호 검색");
        System.out.println("2. 제목, 저자, 출판사 통합 검색");
        System.out.println("0. 취소");

        int choice = readInt("검색 방법: ");

        switch (choice) {

            case 1:
                int id = readPositiveInt("도서 번호: ");
                Book book = manager.findBookById(id);

                if (book == null) {
                    System.out.println("도서를 찾을 수 없습니다.");
                } else {
                    printBook(book);
                }
                break;

            case 2:
                String keyword = readText("검색어: ");
                printBooks(manager.findBooks(keyword));
                break;

            case 0:
                return;

            default:
                System.out.println("잘못된 검색 방법입니다.");
        }
    }


    // 도서 정보 수정
    private void updateBook() {

        System.out.println("\n===== 도서 정보 수정 =====");

        int id = readPositiveInt("도서 번호: ");

        Book book = manager.findBookById(id);

        if (book == null) {
            System.out.println("등록되지 않은 도서입니다.");
            return;
        }

        printBook(book);

        String title = readText("변경할 제목: ");
        String author = readText("변경할 저자: ");
        String publisher = readText("변경할 출판사: ");

        finish(manager.updateBook(id, title, author, publisher),
                "도서 정보가 수정되었습니다.");
    }


    // 재고 증가
    private void addQuantity() {

        System.out.println("\n===== 재고 증가 =====");

        int id = readPositiveInt("도서 번호: ");

        Book book = manager.findBookById(id);

        if (book == null) {
            System.out.println("등록되지 않은 도서입니다.");
            return;
        }

        printBook(book);

        int quantity = readPositiveInt("증가할 수량: ");

        finish(manager.addBookQuantity(id, quantity),
                "재고 증가가 완료되었습니다.");
    }


    // 재고 감소
    private void removeQuantity() {

        System.out.println("\n===== 재고 감소 =====");

        int id = readPositiveInt("도서 번호: ");

        Book book = manager.findBookById(id);

        if (book == null) {
            System.out.println("등록되지 않은 도서입니다.");
            return;
        }

        printBook(book);

        int quantity = readPositiveInt("감소할 수량: ");

        String result = manager.removeBookQuantity(id, quantity);

        // 유실 확인이 필요한 경우
        if (result.startsWith("대여 상태의 도서 ")) {

            System.out.println(result);

            int choice = readChoice();

            if (choice == 0) {
                System.out.println("재고 감소가 취소되었습니다.");
                return;
            }

            finish(manager.confirmLostQuantity(id, quantity, choice),
                    "재고 감소 및 유실 처리가 완료되었습니다.");

            return;
        }

        finish(result, "재고 감소가 완료되었습니다.");
    }


    // 도서 삭제
    private void removeBook() {

        System.out.println("\n===== 도서 삭제 =====");

        int id = readPositiveInt("도서 번호: ");

        Book book = manager.findBookById(id);

        if (book == null) {
            System.out.println("등록되지 않은 도서입니다.");
            return;
        }

        printBook(book);

        if (book.getBorrowedQuantity() > 0) {
            System.out.println(
                    "대여 중인 도서가 있어 삭제할 수 없습니다.");
            return;
        }

        if (confirm("해당 도서를 삭제하시겠습니까?")) {

            finish(manager.removeBook(id),
                    "도서 삭제가 완료되었습니다.");

        } else {
            System.out.println("도서 삭제가 취소되었습니다.");
        }
    }


    // 도서 한 종류 출력
    private void printBook(Book book) {

        System.out.println("----------------------------");
        System.out.println("도서 번호: " + book.getBookId());
        System.out.println("제목: " + book.getTitle());
        System.out.println("저자: " + book.getAuthor());
        System.out.println("출판사: " + book.getPublisher());
        System.out.println("전체 보유: " + book.getTotalQuantity() + "권");
        System.out.println("대여 중: " + book.getBorrowedQuantity() + "권");
        System.out.println("대여 가능: " + book.getAvailableQuantity() + "권");

        if (book.isAvailable()) {
            System.out.println("상태: 대여 가능");
        } else {
            System.out.println("상태: 대여 불가");
        }
    }


    // 도서 목록 출력
    private void printBooks(ArrayList<Book> books) {

        if (books.isEmpty()) {
            System.out.println("조회된 도서가 없습니다.");
            return;
        }

        for (Book book : books) {
            printBook(book);
        }

        System.out.println("총 " + books.size() + "종");
    }


    // ========================================
    // 대여 및 반납
    // ========================================

    // 도서 대여
    private void borrowBook() {

        System.out.println("\n===== 도서 대여 =====");

        if (manager.getMembers().isEmpty()) {
            System.out.println("먼저 회원을 등록해 주세요.");
            return;
        }

        if (manager.getBooks().isEmpty()) {
            System.out.println("먼저 도서를 등록해 주세요.");
            return;
        }

        printMembers(manager.getMembers());

        int memberId = readPositiveInt("대여할 회원 번호: ");

        if (manager.findMemberById(memberId) == null) {
            System.out.println("등록되지 않은 회원입니다.");
            return;
        }

        printBooks(manager.getBooks());

        int bookId = readPositiveInt("대여할 도서 번호: ");

        finish(manager.borrowBook(memberId, bookId),
                "도서 대여가 완료되었습니다.");
    }


    // 도서 반납
    private void returnBook() {

        System.out.println("\n===== 도서 반납 =====");

        ArrayList<Loan> activeLoans = manager.getActiveLoans();

        if (activeLoans.isEmpty()) {
            System.out.println("현재 반납할 도서가 없습니다.");
            return;
        }

        printLoans(activeLoans);

        int loanId = readPositiveInt("반납할 대여 번호: ");

        finish(manager.returnBook(loanId),
                "도서 반납이 완료되었습니다.");
    }


    // ========================================
    // 대여 현황 관리
    // ========================================

    private void loanMenu() {

        while (true) {

            System.out.println("\n===== 대여 현황 관리 =====");
            System.out.println("1. 전체 대여 기록");
            System.out.println("2. 현재 대여 중인 도서");
            System.out.println("3. 회원별 대여 기록");
            System.out.println("4. 도서별 대여 기록");
            System.out.println("5. 연체 도서 조회");
            System.out.println("0. 이전 메뉴");

            int choice = readInt("메뉴를 선택하세요: ");

            switch (choice) {

                case 1:
                    printLoans(manager.getLoans());
                    break;

                case 2:
                    printLoans(manager.getActiveLoans());
                    break;

                case 3:
                    int memberId = readPositiveInt("회원 번호: ");
                    printLoans(manager.findLoansByMemberId(memberId));
                    break;

                case 4:
                    int bookId = readPositiveInt("도서 번호: ");
                    printLoans(manager.findLoansByBookId(bookId));
                    break;

                case 5:
                    printLoans(manager.getOverdueLoans());
                    break;

                case 0:
                    return;

                default:
                    System.out.println("잘못된 메뉴입니다.");
            }
        }
    }


    // 대여 기록 목록 출력
    private void printLoans(ArrayList<Loan> loans) {

        if (loans.isEmpty()) {
            System.out.println("조회된 대여 기록이 없습니다.");
            return;
        }

        for (Loan loan : loans) {

            Member member = manager.findMemberById(loan.getMemberId());
            Book book = manager.findBookById(loan.getBookId());

            String memberName = "탈퇴한 회원";
            String bookTitle = "삭제된 도서";

            if (member != null) {
                memberName = member.getName();
            }

            if (book != null) {
                bookTitle = book.getTitle();
            }

            System.out.println("----------------------------");
            System.out.println("대여 번호: " + loan.getLoanId());
            System.out.println("회원 번호: " + loan.getMemberId());
            System.out.println("회원 이름: " + memberName);
            System.out.println("도서 번호: " + loan.getBookId());
            System.out.println("도서 제목: " + bookTitle);
            System.out.println("대여 날짜: " + loan.getLoanDate());
            System.out.println("반납 예정일: " + loan.getDueDate());

            if (loan.getReturnDate() != null) {
                System.out.println("반납 날짜: " + loan.getReturnDate());
            } else {
                System.out.println("반납 날짜: 없음");
            }

            System.out.println("상태: " + loan.getStatus());
        }

        System.out.println("총 " + loans.size() + "건");
    }


    // ========================================
    // 사용자 입력 처리
    // ========================================

    // 정수 입력
    private int readInt(String message) {

        while (true) {

            System.out.print(message);

            String input = scanner.nextLine().trim();

            try {
                return Integer.parseInt(input);

            } catch (NumberFormatException e) {
                System.out.println("숫자를 입력해 주세요.");
            }
        }
    }


    // 양의 정수 입력
    private int readPositiveInt(String message) {

        while (true) {

            int value = readInt(message);

            if (value > 0) {
                return value;
            }

            System.out.println("1 이상의 숫자를 입력해 주세요.");
        }
    }


    // 문자열 입력
    private String readText(String message) {

        while (true) {

            System.out.print(message);

            String value = scanner.nextLine().trim();

            if (value.isEmpty()) {

                System.out.println("내용을 입력해 주세요.");

            } else if (value.contains(",") || value.contains("\"")) {

                System.out.println(
                        "쉼표와 큰따옴표는 사용할 수 없습니다.");

            } else {
                return value;
            }
        }
    }


    // 확인 또는 취소 입력
    private int readChoice() {

        while (true) {

            int choice = readInt("선택: ");

            if (choice == 1 || choice == 0) {
                return choice;
            }

            System.out.println("1 또는 0을 입력해 주세요.");
        }
    }


    // 사용자 확인
    private boolean confirm(String message) {

        System.out.println(message);
        System.out.println("1. 확인");
        System.out.println("0. 취소");

        return readChoice() == 1;
    }


    // ========================================
    // 결과 출력 및 자동 저장
    // ========================================

    private void finish(String result, String successMessage) {

        System.out.println(result);

        if (result.startsWith(successMessage)) {
            dirty = true;
            saveData();
        }
    }


    // 파일 저장
    private boolean saveData() {

        try {

            fileManager.save(manager);

            dirty = false;

            System.out.println("[자동 저장 완료]");
            return true;

        } catch (IOException e) {

            dirty = true;

            System.out.println("[파일 저장 실패]");
            System.out.println("오류 원인: " + e.getMessage());
            System.out.println(
                    "일부 파일이 저장되지 않았을 수 있습니다.");
            System.out.println(
                    "다음 데이터 변경 또는 종료 시 다시 저장합니다.");

            return false;
        }
    }
}