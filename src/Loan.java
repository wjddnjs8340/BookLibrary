import java.time.LocalDate;

public class Loan {

    private final int loanId;
    private final int memberId;
    private final int bookId;

    private final LocalDate loanDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    private boolean lost;

    public Loan(int loanId, int memberId, int bookId) {
        this.loanId = loanId;
        this.memberId = memberId;
        this.bookId = bookId;

        this.loanDate = LocalDate.now();
        this.dueDate = loanDate.plusDays(14);
        this.returnDate = null;
        this.lost = false;
    }

    // 파일에서 기존 대여 기록을 복원하기 위한 생성자
    public Loan(int loanId, int memberId, int bookId,
                LocalDate loanDate, LocalDate dueDate,
                LocalDate returnDate, boolean lost) {

        if (loanDate == null || dueDate == null
                || dueDate.isBefore(loanDate)) {
            throw new IllegalArgumentException("잘못된 대여 날짜입니다.");
        }

        if (returnDate != null && returnDate.isBefore(loanDate)) {
            throw new IllegalArgumentException("잘못된 반납 날짜입니다.");
        }

        if (lost && returnDate != null) {
            throw new IllegalArgumentException("잘못된 대여 상태입니다.");
        }

        this.loanId = loanId;
        this.memberId = memberId;
        this.bookId = bookId;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.lost = lost;
    }


    public int getLoanId() {
        return loanId;
    }

    public int getMemberId() {
        return memberId;
    }

    public int getBookId() {
        return bookId;
    }

    public LocalDate getLoanDate() {
        return loanDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    // 반납 여부
    public boolean isReturned() {
        return returnDate != null;
    }

    // 유실 여부
    public boolean isLost() {
        return lost;
    }

    // 현재 대여 중인지 확인
    public boolean isActive() {
        return !isReturned() && !isLost();
    }

    // 연체 여부
    public boolean isOverdue() {
        return isActive()
                && LocalDate.now().isAfter(dueDate);
    }

    // 반납 처리
    public boolean returnBook() {
        if (!isActive()) {
            return false;
        }

        returnDate = LocalDate.now();
        return true;
    }

    // 유실 처리
    public boolean markAsLost() {
        if (!isActive()) {
            return false;
        }

        lost = true;
        return true;
    }

    // 현재 대여 상태 확인
    public String getStatus() {

        if (isLost()) {
            return "유실";
        }

        if (isReturned()) {
            return "반납 완료";
        }

        if (isOverdue()) {
            return "연체 중";
        }

        return "대여 중";
    }
}