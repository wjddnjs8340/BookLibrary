import java.io.IOException;

public class Main {

    public static void main(String[] args) {

        LibraryManager manager = new LibraryManager();
        FileManager fileManager = new FileManager();

        try {

            fileManager.load(manager);

            System.out.println("데이터 불러오기 완료");

        } catch (IOException e) {

            System.out.println("데이터를 불러올 수 없습니다.");
            System.out.println("오류 원인: " + e.getMessage());
            System.out.println("프로그램을 종료합니다.");

            return;
        }

        LibraryUI ui = new LibraryUI(manager, fileManager);

        ui.run();
    }
}