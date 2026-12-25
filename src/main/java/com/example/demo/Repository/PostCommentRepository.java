package com.example.demo.Repository;

import com.example.demo.Entity.PostComment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PostCommentRepository extends JpaRepository<PostComment, Long> {
    List<PostComment> findByPostIdOrderByIdAsc(Long postId);
    List<PostComment> findByPostIdInOrderByIdAsc(List<Long> postIds);
}
