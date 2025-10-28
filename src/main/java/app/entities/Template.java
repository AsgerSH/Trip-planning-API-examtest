package app.entities;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Entity

@Table(name = "template")
public class Template {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "template_id", nullable = false, unique = true)
    private Integer templateId;

    @Column(name = "template_name", nullable = false)
    private String templateName;

    @Column(name = "template_type", nullable = false)
    private String templateType;



    /* Relations (examples from Phonyfy API)

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "main_artist_id",
            nullable = false,
    foreignKey = @ForeignKey(name = "fk_song_main_artist"))
    private Artist mainArtist;


    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "album_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_song_album"))
    private Album album;

    @ManyToMany(mappedBy = "songs")
    private Set<Playlist> playlists = new HashSet<>();

    @OneToMany(mappedBy = "artist", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @Builder.Default
    @ToString.Exclude
    private Set<Album> albumSet = new HashSet<>();


     */

}
