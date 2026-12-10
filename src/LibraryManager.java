import java.util.ArrayList;

public class LibraryManager {

    // ========================================
    // 필드
    // ========================================

    private final ArrayList<Member> members = new ArrayList<>();
    private final ArrayList<Book> books = new ArrayList<>();
    private final ArrayList<Loan> loans = new ArrayList<>();

    private int nextMemberId = 1;
    private int nextBookId = 1;
    private int nextLoanId = 1;


    // ========================================
    // 회원 관리
    // ========================================

    // 회원 등록
    public String registerMember(String name, String phoneNumber) {

        if (isBlank(name)) {
            return "회원 이름을 입력해 주세요.";
        }

        if (isBlank(phoneNumber)) {
            return "전화번호를 입력해 주세요.";
        }

        if (containsInvalidCsvCharacter(name)
                || containsInvalidCsvCharacter(phoneNumber)) {

            return "쉼표, 큰따옴표, 줄바꿈은 사용할 수 없습니다."
                    + "\n다시 입력해 주세요.";
        }

        name = name.trim();
        phoneNumber = phoneNumber.trim();

        if (!isValidPhoneNumber(phoneNumber)) {
            return "올바른 전화번호를 입력해 주세요."
                    + "\n예시: 010-1234-5678";
        }

        phoneNumber = normalizePhoneNumber(phoneNumber);

        if (isDuplicatePhoneNumber(phoneNumber)) {
            return "이미 등록된 전화번호입니다.";
        }

        Member member = new Member(
                nextMemberId++, name, phoneNumber);

        members.add(member);

        return "회원 등록이 완료되었습니다."
                + "\n회원 번호: " + member.getMemberId();
    }


    // 회원 번호 검색
    public Member findMemberById(int memberId) {

        for (Member member : members) {
            if (member.getMemberId() == memberId) {
                return member;
            }
        }

        return null;
    }


    // 회원 이름 검색
    public ArrayList<Member> findMembersByName(String name) {

        ArrayList<Member> result = new ArrayList<>();

        if (isBlank(name)) {
            return result;
        }

        for (Member member : members) {
            if (member.getName().contains(name.trim())) {
                result.add(member);
            }
        }

        return result;
    }


    // 전체 회원 조회
    public ArrayList<Member> getMembers() {
        return new ArrayList<>(members);
    }


    // 전화번호 중복 확인
    public boolean isDuplicatePhoneNumber(String phoneNumber) {

        for (Member member : members) {

            if (member.getPhoneNumber().replace("-", "")
                    .equals(phoneNumber.replace("-", ""))) {
                return true;
            }
        }

        return false;
    }


    // 회원 정보 수정
    public String updateMember(int memberId,
                               String name,
                               String phoneNumber) {

        Member member = findMemberById(memberId);

        if (member == null) {
            return "등록되지 않은 회원입니다.";
        }

        if (isBlank(name)) {
            return "회원 이름을 입력해 주세요.";
        }

        if (isBlank(phoneNumber)) {
            return "전화번호를 입력해 주세요.";
        }

        if (containsInvalidCsvCharacter(name)
                || containsInvalidCsvCharacter(phoneNumber)) {

            return "쉼표, 큰따옴표, 줄바꿈은 사용할 수 없습니다."
                    + "\n다시 입력해 주세요.";
        }

        name = name.trim();
        phoneNumber = phoneNumber.trim();

        if (!isValidPhoneNumber(phoneNumber)) {
            return "올바른 전화번호를 입력해 주세요."
                    + "\n예시: 010-1234-5678";
        }

        phoneNumber = normalizePhoneNumber(phoneNumber);

        if (!member.getPhoneNumber().replace("-", "")
                .equals(phoneNumber.replace("-", ""))
                && isDuplicatePhoneNumber(phoneNumber)) {

            return "다른 회원이 사용 중인 전화번호입니다.";
        }

        member.updateInfo(name, phoneNumber);

        return "회원 정보가 수정되었습니다.";
    }


    // 회원의 대여 중인 도서 확인
    public boolean hasBorrowedBooks(int memberId) {

        for (Loan loan : loans) {

            if (loan.getMemberId() == memberId
                    && loan.isActive()) {
                return true;
            }
        }

        return false;
    }


    // 회원 탈퇴
    public String removeMember(int memberId) {

        Member member = findMemberById(memberId);

        if (member == null) {
            return "등록되지 않은 회원입니다.";
        }

        if (hasBorrowedBooks(memberId)) {
            return "대여 중인 도서가 있어 불가합니다.";
        }

        members.remove(member);

        return "회원 탈퇴가 완료되었습니다.";
    }


    // ========================================
    // 도서 관리
    // ========================================

    // 신규 도서 등록
    public String registerBook(String title,
                               String author,
                               String publisher,
                               int quantity) {

        if (isBlank(title) || isBlank(author)
                || isBlank(publisher)) {

            return "제목, 저자, 출판사를 모두 입력해 주세요.";
        }

        if (containsInvalidCsvCharacter(title)
                || containsInvalidCsvCharacter(author)
                || containsInvalidCsvCharacter(publisher)) {

            return "쉼표, 큰따옴표, 줄바꿈은 사용할 수 없습니다."
                    + "\n다시 입력해 주세요.";
        }

        if (quantity <= 0) {
            return "1권 이상의 수량을 입력해 주세요.";
        }

        Book existing = findSameBook(title, author, publisher);

        if (existing != null) {

            return "이미 등록된 도서입니다."
                    + "\n도서 번호: " + existing.getBookId()
                    + "\n현재 보유 수량: "
                    + existing.getTotalQuantity() + "권"
                    + "\n기존 도서의 재고를 증가시키시겠습니까?"
                    + "\n1. 확인  0. 취소";
        }

        Book book = new Book(
                nextBookId++,
                title.trim(),
                author.trim(),
                publisher.trim(),
                quantity
        );

        books.add(book);

        return "도서 등록이 완료되었습니다."
                + "\n도서 번호: " + book.getBookId();
    }


    // 도서 번호 검색
    public Book findBookById(int bookId) {

        for (Book book : books) {

            if (book.getBookId() == bookId) {
                return book;
            }
        }

        return null;
    }


    // 제목, 저자, 출판사 통합 검색
    public ArrayList<Book> findBooks(String keyword) {

        ArrayList<Book> result = new ArrayList<>();

        if (isBlank(keyword)) {
            return result;
        }

        keyword = keyword.trim().toLowerCase();

        for (Book book : books) {

            if (book.getTitle().toLowerCase().contains(keyword)
                    || book.getAuthor().toLowerCase().contains(keyword)
                    || book.getPublisher().toLowerCase().contains(keyword)) {

                result.add(book);
            }
        }

        return result;
    }


    // 동일 도서 확인
    public Book findSameBook(String title,
                             String author,
                             String publisher) {

        if (isBlank(title) || isBlank(author)
                || isBlank(publisher)) {

            return null;
        }

        for (Book book : books) {

            if (book.getTitle().equalsIgnoreCase(title.trim())
                    && book.getAuthor().equalsIgnoreCase(author.trim())
                    && book.getPublisher().equalsIgnoreCase(publisher.trim())) {

                return book;
            }
        }

        return null;
    }


    // 전체 도서 조회
    public ArrayList<Book> getBooks() {
        return new ArrayList<>(books);
    }


    // 도서 정보 수정
    public String updateBook(int bookId,
                             String title,
                             String author,
                             String publisher) {

        Book book = findBookById(bookId);

        if (book == null) {
            return "등록되지 않은 도서입니다.";
        }

        if (isBlank(title) || isBlank(author)
                || isBlank(publisher)) {

            return "제목, 저자, 출판사를 모두 입력해 주세요.";
        }

        if (containsInvalidCsvCharacter(title)
                || containsInvalidCsvCharacter(author)
                || containsInvalidCsvCharacter(publisher)) {

            return "쉼표, 큰따옴표, 줄바꿈은 사용할 수 없습니다."
                    + "\n다시 입력해 주세요.";
        }

        Book existing = findSameBook(title, author, publisher);

        if (existing != null && existing.getBookId() != bookId) {

            return "동일한 정보의 도서가 이미 존재합니다.";
        }

        book.updateInfo(
                title.trim(),
                author.trim(),
                publisher.trim()
        );

        return "도서 정보가 수정되었습니다.";
    }


    // 도서 재고 증가
    public String addBookQuantity(int bookId, int quantity) {

        Book book = findBookById(bookId);

        if (book == null) {
            return "등록되지 않은 도서입니다.";
        }

        if (quantity <= 0) {
            return "1권 이상의 수량을 입력해 주세요.";
        }

        if (quantity > Integer.MAX_VALUE - book.getTotalQuantity()) {

            return "등록할 수 있는 최대 수량을 초과했습니다.";
        }

        if (!book.addQuantity(quantity)) {
            return "재고 증가에 실패했습니다.";
        }

        return "재고 증가가 완료되었습니다."
                + getBookQuantityInfo(book);
    }


    // 도서 재고 감소
    public String removeBookQuantity(int bookId, int quantity) {

        Book book = findBookById(bookId);

        if (book == null) {
            return "등록되지 않은 도서입니다.";
        }

        if (quantity <= 0) {
            return "1권 이상의 수량을 입력해 주세요.";
        }

        if (quantity > book.getTotalQuantity()) {

            return "전체 보유 수량을 초과했습니다."
                    + getBookQuantityInfo(book);
        }

        if (quantity > book.getAvailableQuantity()) {

            int lostQuantity =
                    quantity - book.getAvailableQuantity();

            return "대여 상태의 도서 "
                    + lostQuantity + "권이 포함되어 있습니다."
                    + "\n등록 순서대로 미반납 기록이 유실 처리됩니다."
                    + "\n유실 처리가 맞습니까?"
                    + "\n1. 확인  0. 취소";
        }

        if (!book.removeQuantity(quantity)) {
            return "재고 감소에 실패했습니다.";
        }

        return "재고 감소가 완료되었습니다."
                + getBookQuantityInfo(book);
    }


    // 도서 삭제
    public String removeBook(int bookId) {

        Book book = findBookById(bookId);

        if (book == null) {
            return "등록되지 않은 도서입니다.";
        }

        if (book.getBorrowedQuantity() > 0) {

            return "대여 중인 도서가 있어 삭제할 수 없습니다."
                    + getBookQuantityInfo(book);
        }

        books.remove(book);

        return "도서 삭제가 완료되었습니다.";
    }


    // ========================================
    // 대여 및 반납
    // ========================================

    // 도서 대여
    public String borrowBook(int memberId, int bookId) {

        Member member = findMemberById(memberId);
        Book book = findBookById(bookId);

        if (member == null) {
            return "등록되지 않은 회원입니다.";
        }

        if (book == null) {
            return "등록되지 않은 도서입니다.";
        }

        if (!book.isAvailable()) {
            return "현재 대여 가능한 도서가 없습니다.";
        }

        Loan loan = new Loan(
                nextLoanId, memberId, bookId);

        if (!book.borrow()) {
            return "도서 대여에 실패했습니다.";
        }

        loans.add(loan);
        nextLoanId++;

        return "도서 대여가 완료되었습니다."
                + "\n대여 번호: " + loan.getLoanId()
                + "\n회원 이름: " + member.getName()
                + "\n도서 제목: " + book.getTitle()
                + "\n대여 날짜: " + loan.getLoanDate()
                + "\n반납 예정일: " + loan.getDueDate()
                + getBookQuantityInfo(book);
    }


    // 도서 반납
    public String returnBook(int loanId) {

        Loan loan = findLoanById(loanId);

        if (loan == null) {
            return "존재하지 않는 대여 기록입니다.";
        }

        if (loan.isReturned()) {

            return "이미 반납된 도서입니다."
                    + "\n반납 날짜: " + loan.getReturnDate();
        }

        if (loan.isLost()) {

            return "유실 처리된 도서이므로 반납할 수 없습니다.";
        }

        Book book = findBookById(loan.getBookId());

        if (book == null) {
            return "도서 정보를 찾을 수 없습니다.";
        }

        boolean overdue = loan.isOverdue();

        if (!book.returnBook()) {
            return "대여 수량과 기록이 일치하지 않습니다.";
        }

        loan.returnBook();

        String message = "도서 반납이 완료되었습니다."
                + "\n도서 제목: " + book.getTitle()
                + "\n반납 날짜: " + loan.getReturnDate();

        if (overdue) {
            message += "\n반납 예정일을 초과한 도서입니다.";
        }

        return message + getBookQuantityInfo(book);
    }


    // 대여 번호 검색
    public Loan findLoanById(int loanId) {

        for (Loan loan : loans) {

            if (loan.getLoanId() == loanId) {
                return loan;
            }
        }

        return null;
    }


    // 전체 대여 기록 조회
    public ArrayList<Loan> getLoans() {
        return new ArrayList<>(loans);
    }


    // 현재 대여 중인 기록 조회
    public ArrayList<Loan> getActiveLoans() {

        ArrayList<Loan> result = new ArrayList<>();

        for (Loan loan : loans) {

            if (loan.isActive()) {
                result.add(loan);
            }
        }

        return result;
    }


    // 회원별 대여 기록 조회
    public ArrayList<Loan> findLoansByMemberId(int memberId) {

        ArrayList<Loan> result = new ArrayList<>();

        for (Loan loan : loans) {

            if (loan.getMemberId() == memberId) {
                result.add(loan);
            }
        }

        return result;
    }


    // 도서별 대여 기록 조회
    public ArrayList<Loan> findLoansByBookId(int bookId) {

        ArrayList<Loan> result = new ArrayList<>();

        for (Loan loan : loans) {

            if (loan.getBookId() == bookId) {
                result.add(loan);
            }
        }

        return result;
    }


    // 연체 도서 조회
    public ArrayList<Loan> getOverdueLoans() {

        ArrayList<Loan> result = new ArrayList<>();

        for (Loan loan : loans) {

            if (loan.isOverdue()) {
                result.add(loan);
            }
        }

        return result;
    }


    // ========================================
    // 도서 유실 처리
    // ========================================

    public String confirmLostQuantity(int bookId,
                                      int quantity,
                                      int choice) {

        if (choice == 0) {
            return "재고 감소가 취소되었습니다.";
        }

        if (choice != 1) {
            return "1 또는 0을 입력해 주세요.";
        }

        Book book = findBookById(bookId);

        if (book == null) {
            return "등록되지 않은 도서입니다.";
        }

        if (quantity <= 0) {
            return "1권 이상의 수량을 입력해 주세요.";
        }

        if (quantity > book.getTotalQuantity()) {

            return "전체 보유 수량을 초과했습니다."
                    + getBookQuantityInfo(book);
        }

        int available = book.getAvailableQuantity();

        // 유실 처리가 필요 없는 경우
        if (quantity <= available) {
            return removeBookQuantity(bookId, quantity);
        }

        int lostQuantity = quantity - available;

        ArrayList<Loan> activeLoans = new ArrayList<>();

        // 해당 도서의 미반납 기록 조회
        for (Loan loan : loans) {

            if (loan.getBookId() == bookId
                    && loan.isActive()) {

                activeLoans.add(loan);
            }
        }

        // 대여 수량과 기록 일치 여부 확인
        if (activeLoans.size() != book.getBorrowedQuantity()) {

            return "대여 수량과 기록이 일치하지 않아 "
                    + "유실 처리를 진행할 수 없습니다.";
        }

        // 재고 감소
        if (!book.removeLostQuantity(quantity)) {
            return "재고 감소에 실패했습니다.";
        }

        // 등록 순서대로 대여 기록 유실 처리
        for (int i = 0; i < lostQuantity; i++) {

            activeLoans.get(i).markAsLost();
        }

        return "재고 감소 및 유실 처리가 완료되었습니다."
                + "\n일반 감소 수량: " + available + "권"
                + "\n유실 처리 수량: " + lostQuantity + "권"
                + getBookQuantityInfo(book);
    }


    // ========================================
    // 파일 저장 및 데이터 복원
    // ========================================

    // 다음 회원 번호 조회
    public int getNextMemberId() {
        return nextMemberId;
    }


    // 다음 도서 번호 조회
    public int getNextBookId() {
        return nextBookId;
    }


    // 다음 대여 번호 조회
    public int getNextLoanId() {
        return nextLoanId;
    }


    // CSV 파일에서 불러온 데이터 복원
    public void restoreData(ArrayList<Member> loadedMembers,
                            ArrayList<Book> loadedBooks,
                            ArrayList<Loan> loadedLoans,
                            int memberSequence,
                            int bookSequence,
                            int loanSequence) {

        // 자동 증가 번호 검증
        if (memberSequence <= 0
                || bookSequence <= 0
                || loanSequence <= 0) {

            throw new IllegalArgumentException(
                    "잘못된 자동 증가 번호입니다.");
        }

        ArrayList<Integer> memberIds = new ArrayList<>();
        ArrayList<Integer> bookIds = new ArrayList<>();
        ArrayList<Integer> loanIds = new ArrayList<>();


        // 회원 번호 검증
        for (Member member : loadedMembers) {

            int id = member.getMemberId();

            if (id <= 0
                    || id >= memberSequence
                    || memberIds.contains(id)) {

                throw new IllegalArgumentException(
                        "잘못된 회원 번호입니다.");
            }

            memberIds.add(id);
        }


        // 도서 번호 검증
        for (Book book : loadedBooks) {

            int id = book.getBookId();

            if (id <= 0
                    || id >= bookSequence
                    || bookIds.contains(id)) {

                throw new IllegalArgumentException(
                        "잘못된 도서 번호입니다.");
            }

            bookIds.add(id);
        }


        // 대여 기록 검증
        for (Loan loan : loadedLoans) {

            int id = loan.getLoanId();

            if (id <= 0
                    || id >= loanSequence
                    || loanIds.contains(id)
                    || loan.getMemberId() <= 0
                    || loan.getMemberId() >= memberSequence
                    || loan.getBookId() <= 0
                    || loan.getBookId() >= bookSequence) {

                throw new IllegalArgumentException(
                        "잘못된 대여 기록입니다.");
            }

            loanIds.add(id);

            // 현재 대여 중이라면 회원과 도서가 존재해야 함
            if (loan.isActive()
                    && (!memberIds.contains(loan.getMemberId())
                    || !bookIds.contains(loan.getBookId()))) {

                throw new IllegalArgumentException(
                        "대여 중인 회원 또는 도서 정보가 없습니다.");
            }
        }


        // 도서별 대여 수량과 실제 대여 기록 검증
        for (Book book : loadedBooks) {

            int count = 0;

            for (Loan loan : loadedLoans) {

                if (loan.getBookId() == book.getBookId()
                        && loan.isActive()) {

                    count++;
                }
            }

            if (count != book.getBorrowedQuantity()) {

                throw new IllegalArgumentException(
                        "대여 수량과 대여 기록이 일치하지 않습니다."
                                + "\n도서 번호: " + book.getBookId());
            }
        }


        // 모든 검증 완료 후 기존 데이터 초기화
        members.clear();
        books.clear();
        loans.clear();

        // 파일에서 불러온 데이터 추가
        members.addAll(loadedMembers);
        books.addAll(loadedBooks);
        loans.addAll(loadedLoans);

        // 자동 증가 번호 복원
        this.nextMemberId = memberSequence;
        this.nextBookId = bookSequence;
        this.nextLoanId = loanSequence;
    }


    // ========================================
    // 공통 메서드
    // ========================================

    // 빈 문자열 확인
    private boolean isBlank(String value) {

        return value == null || value.trim().isEmpty();
    }


    // CSV에 저장할 수 없는 문자 확인
    private boolean containsInvalidCsvCharacter(String value) {

        return value.contains(",")
                || value.contains("\"")
                || value.contains("\n")
                || value.contains("\r");
    }


    // 도서 재고 정보 반환
    private String getBookQuantityInfo(Book book) {

        return "\n전체 보유 수량: "
                + book.getTotalQuantity() + "권"
                + "\n대여 중인 수량: "
                + book.getBorrowedQuantity() + "권"
                + "\n대여 가능 수량: "
                + book.getAvailableQuantity() + "권";
    }

    // 전화번호 형식 검사
    private boolean isValidPhoneNumber(String phoneNumber) {

        return phoneNumber.matches("010-[0-9]{4}-[0-9]{4}")
                || phoneNumber.matches("010[0-9]{8}");
    }

    // 전화번호 형식 통일
    private String normalizePhoneNumber(String phoneNumber) {

        String number = phoneNumber.replace("-", "");

        return number.substring(0, 3) + "-"
                + number.substring(3, 7) + "-"
                + number.substring(7);
    }
}