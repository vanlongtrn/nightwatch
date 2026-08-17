package de.thk.gm.wd.movienight.notification.application

import de.thk.gm.wd.movienight.movie.domain.Movie
import de.thk.gm.wd.movienight.movie.domain.MovieRepository
import de.thk.gm.wd.movienight.movienight.domain.Movienight
import de.thk.gm.wd.movienight.notification.domain.FilmSubscription
import de.thk.gm.wd.movienight.notification.domain.FilmSubscriptionRepository
import de.thk.gm.wd.movienight.notification.domain.Notification
import de.thk.gm.wd.movienight.notification.domain.NotificationRepository
import de.thk.gm.wd.movienight.user.application.UserService
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class NotificationService(
    private val subscriptionRepository: FilmSubscriptionRepository,
    private val notificationRepository: NotificationRepository,
    private val userService: UserService,
    private val movieRepository: MovieRepository,
    private val emailService: EmailService,
) {
    // Nutzer abonniert einen Film ("benachrichtige mich, wenn er gezeigt wird")
    fun subscribe(username: String, movieId: UUID) {
        val user = userService.getByUsername(username) ?: return
        val movie = movieRepository.findById(movieId).orElse(null) ?: return
        if (!subscriptionRepository.existsByUserIdAndMovieId(user.id, movie.id)) {
            val subscription = FilmSubscription()
            subscription.user = user
            subscription.movie = movie
            subscriptionRepository.save(subscription)
        }
    }

    // Wird ausgeloest, sobald ein Film einem Filmabend zugewiesen wird.
    // Erzeugt fuer jeden Abonnenten eine Benachrichtigung (persistent) + schickt eine E-Mail.
    fun notifyFilmShown(movie: Movie, movienight: Movienight) {
        val message = "Der Film \"${movie.title}\" wird beim Filmabend \"${movienight.name}\" gezeigt!"
        subscriptionRepository.findByMovieId(movie.id).forEach { subscription ->
            val user = subscription.user ?: return@forEach

            val notification = Notification()
            notification.username = user.username
            notification.message = message
            notificationRepository.save(notification)

            if (user.email.isNotBlank()) {
                emailService.send(user.email, "Filmabend-Benachrichtigung", message)
            }
        }
    }

    // Ungelesene Benachrichtigungen holen und als gelesen markieren (fuer die Anzeige)
    fun consumeUnread(username: String): List<String> {
        val unread = notificationRepository.findByUsernameAndIsReadFalseOrderByCreatedAt(username)
        unread.forEach { it.isRead = true }
        notificationRepository.saveAll(unread)
        return unread.map { it.message }
    }
}
