package jsonplaceholder.models;

public record Post(Integer userId, Integer id, String title, String body) {

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {

        private Integer userId;
        private Integer id;
        private String title;
        private String body;

        private Builder() {
        }

        public Builder userId(Integer userId) {
            this.userId = userId;
            return this;
        }

        public Builder id(Integer id) {
            this.id = id;
            return this;
        }

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder body(String body) {
            this.body = body;
            return this;
        }

        public Post build() {
            return new Post(userId, id, title, body);
        }
    }
}
