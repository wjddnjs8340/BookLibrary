public class Book {

    private final int bookId;
    private String title;
    private String author;
    private String publisher;
    private int totalQuantity;
    private int borrowedQuantity;

    // 생성자
    public Book(int bookId, String title, String author,
                String publisher, int totalQuantity) {

        if (totalQuantity < 0) {
            throw new IllegalArgumentException("잘못된 수량입니다.");
        }

        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.publisher = publisher;
        this.totalQuantity = totalQuantity;
        this.borrowedQuantity = 0;
    }

    // 파일에서 기존 도서 정보를 복원하기 위한 생성자
    public Book(int bookId, String title, String author,
                String publisher, int totalQuantity,
                int borrowedQuantity) {

        this(bookId, title, author, publisher, totalQuantity);

        if (borrowedQuantity < 0 || borrowedQuantity > totalQuantity) {
            throw new IllegalArgumentException("잘못된 대여 수량입니다.");
        }

        this.borrowedQuantity = borrowedQuantity;
    }

    // 도서 번호 조회
    public int getBookId() {
        return bookId;
    }

    // 제목 조회
    public String getTitle() {
        return title;
    }

    // 저자 조회
    public String getAuthor() {
        return author;
    }

    // 출판사 조회
    public String getPublisher() {
        return publisher;
    }

    // 전체 보유 수량 조회
    public int getTotalQuantity() {
        return totalQuantity;
    }

    // 대여 중인 수량 조회
    public int getBorrowedQuantity() {
        return borrowedQuantity;
    }

    // 대여 가능한 수량 조회
    public int getAvailableQuantity() {
        return totalQuantity - borrowedQuantity;
    }

    // 대여 가능 여부 확인
    public boolean isAvailable() {
        return getAvailableQuantity() > 0;
    }

    // 재고 증가
    public boolean addQuantity(int quantity) {
        if (quantity > 0) {
            totalQuantity += quantity;
            return true;
        }
        return false;
    }

    // 일반 재고 감소
    public boolean removeQuantity(int quantity) {
        if (quantity > 0 && quantity <= getAvailableQuantity()) {
            totalQuantity -= quantity;
            return true;
        }
        return false;
    }

    // 유실을 포함한 재고 감소
    public boolean removeLostQuantity(int quantity) {
        if (quantity <= 0 || quantity > totalQuantity) {
            return false;
        }

        int available = getAvailableQuantity();

        if (quantity > available) {
            borrowedQuantity -= quantity - available;
        }

        totalQuantity -= quantity;
        return true;
    }

    // 도서 대여
    public boolean borrow() {
        if (isAvailable()) {
            borrowedQuantity++;
            return true;
        }
        return false;
    }

    // 도서 반납
    public boolean returnBook() {
        if (borrowedQuantity > 0) {
            borrowedQuantity--;
            return true;
        }
        return false;
    }

    // 도서 정보 수정
    public void updateInfo(String title, String author,
                           String publisher) {
        this.title = title;
        this.author = author;
        this.publisher = publisher;
    }
}