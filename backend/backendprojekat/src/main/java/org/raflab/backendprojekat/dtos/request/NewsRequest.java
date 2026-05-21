package org.raflab.backendprojekat.dtos.request;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

public class NewsRequest {

    @NotBlank(message = "Naslov vesti je obavezan")
    @Size(max = 255, message = "Naslov ne sme biti duži od 255 karaktera")
    private String title;

    @NotBlank(message = "Sadržaj vesti je obavezan")
    private String content;

    @NotNull(message = "Kategorija je obavezna")
    @Valid
    private CategoryRequest category;

    @NotNull(message = "Autor je obavezan")
    @Valid
    private UserRequest author;

    @Valid
    @Size(max = 10, message = "Vest ne sme imati više od 10 tagova")
    private List<TagRequest> tags = new ArrayList<>();

    public NewsRequest() {}

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public CategoryRequest getCategory() { return category; }
    public void setCategory(CategoryRequest category) { this.category = category; }

    public UserRequest getAuthor() { return author; }
    public void setAuthor(UserRequest author) { this.author = author; }

    public List<TagRequest> getTags() { return tags; }
    public void setTags(List<TagRequest> tags) { this.tags = tags != null ? tags : new ArrayList<>(); }
}


