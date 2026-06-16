package in.co.devabhi.url_shortner.user;

import java.util.Optional;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserService implements UserDetailsService {
    private final UserRepository userRepository;

    public UserService(UserRepository repository) {
        this.userRepository = repository;
    }

    public Optional<User> getMe(Long id) {
        return this.userRepository.findById(id);
    }

    public Optional<User> getMeByEmail(String email) {
        return this.userRepository.findByEmail(email);
    }

    public boolean existByEmail(String email) {
        return this.userRepository.existsByEmail(email);
    }

    public User createUser(User user) {
        return this.userRepository.save(user);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        final User user = this.userRepository.findById(Long.parseLong(username))
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return org.springframework.security.core.userdetails.User.withUsername(username).password(user.getPassword())
                .authorities("USER").build();
    }

}
