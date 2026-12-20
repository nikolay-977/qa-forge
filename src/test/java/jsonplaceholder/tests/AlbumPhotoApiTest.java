package jsonplaceholder.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import jsonplaceholder.base.BaseApiTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Epic("JSONPlaceholder API")
@Feature("Albums and Photos")
class AlbumPhotoApiTest extends BaseApiTest {

    @Test
    @DisplayName("GET /albums возвращает список альбомов")
    @Story("Альбомы")
    @Severity(SeverityLevel.CRITICAL)
    void getAlbums() {
        client.getAlbums()
                .assertStatus(200)
                .assertHeaderContains("content-type", "application/json")
                .assertJsonArraySize(100)
                .assertJsonPath("0.id", 1)
                .assertJsonPath("0.userId", 1);
    }

    @Test
    @DisplayName("GET /albums/1 возвращает альбом пользователя 1")
    @Story("Альбомы")
    @Severity(SeverityLevel.CRITICAL)
    void getAlbumById() {
        client.getAlbum(1)
                .assertStatus(200)
                .assertJsonPath("id", 1)
                .assertJsonPath("userId", 1)
                .assertJsonStringNotEmpty("title");
    }

    @Test
    @DisplayName("GET /albums/1/photos возвращает 50 фотографий альбома")
    @Story("Фотографии")
    @Severity(SeverityLevel.NORMAL)
    void getAlbumPhotos() {
        client.getAlbumPhotos(1)
                .assertStatus(200)
                .assertJsonArraySize(50)
                .assertJsonArrayAllFieldEqual("albumId", 1)
                .assertJsonPath("0.id", 1)
                .assertJsonStringNotEmpty("0.url")
                .assertJsonStringNotEmpty("0.thumbnailUrl");
    }

    @Test
    @DisplayName("GET /photos/1 возвращает фотографию с URL")
    @Story("Фотографии")
    @Severity(SeverityLevel.NORMAL)
    void getPhotoById() {
        client.getPhoto(1)
                .assertStatus(200)
                .assertJsonPath("id", 1)
                .assertJsonPath("albumId", 1)
                .assertJsonStringNotEmpty("title")
                .assertJsonStringNotEmpty("url")
                .assertJsonStringNotEmpty("thumbnailUrl")
                .assertBodyContains("https://");
    }

    @Test
    @DisplayName("GET /users/1/albums возвращает 10 альбомов пользователя 1")
    @Story("Вложенные ресурсы")
    @Severity(SeverityLevel.NORMAL)
    void getUserAlbums() {
        client.getUserAlbums(1)
                .assertStatus(200)
                .assertJsonArraySize(10)
                .assertJsonArrayAllFieldEqual("userId", 1);
    }

    @Test
    @DisplayName("GET /albums/{id} для несуществующего альбома возвращает 404")
    @Story("Отрицательные сценарии")
    @Severity(SeverityLevel.NORMAL)
    void getAlbumNotFound() {
        client.getAlbum(999_999)
                .assertStatus(404);
    }
}
