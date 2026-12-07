package mk.com.finkixp.backend.service.application.impl;

import mk.com.finkixp.backend.dto.CreateSubjectDto;
import mk.com.finkixp.backend.dto.DisplaySubjectDto;
import mk.com.finkixp.backend.model.domain.Subject;
import mk.com.finkixp.backend.model.domain.User;
import mk.com.finkixp.backend.service.application.SubjectApplicationService;
import mk.com.finkixp.backend.service.application.UserTaskProgressService;
import mk.com.finkixp.backend.service.domain.SubjectService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class SubjectApplicationServiceImpl implements SubjectApplicationService {

    private final SubjectService subjectService;
    private final UserTaskProgressService userTaskProgressService;

    public SubjectApplicationServiceImpl(SubjectService subjectService, UserTaskProgressService userTaskProgressService) {
        this.subjectService = subjectService;
        this.userTaskProgressService = userTaskProgressService;
    }

    @Override
    public List<DisplaySubjectDto> findAll() {
        return DisplaySubjectDto.from(subjectService.findAll());
    }

    @Override
    public List<DisplaySubjectDto> findAll(String username) {
        Set<Long> completedTaskIds = userTaskProgressService.completedTaskIds(username);
        return DisplaySubjectDto.from(subjectService.findAll(), completedTaskIds);
    }


    @Override
    public Optional<DisplaySubjectDto> findById(Long id) {
        return subjectService.findById(id).map(DisplaySubjectDto::from);
    }

    @Override
    public Optional<DisplaySubjectDto> findById(Long id, String username) {
        Set<Long> completedTaskIds = userTaskProgressService.completedTaskIds(username);
        return subjectService.findById(id)
                .map(subject -> DisplaySubjectDto.from(subject, completedTaskIds));
    }

    public Optional<DisplaySubjectDto> update(Long id, CreateSubjectDto createSubjectDto) {
        return subjectService.findById(id)  // само id
                .map(existingSubject -> {
                    // го менуваме постоечкиот објект со вредностите од DTO
                    existingSubject.setName(createSubjectDto.name());
                    // го зачувуваме изменетиот објект
                    Subject updated = subjectService.save(existingSubject);
                    return DisplaySubjectDto.from(updated);
                });
    }

    @Override
    public void deleteById(Long id) {
        subjectService.delete(id);
    }

    @Override
    public DisplaySubjectDto save(CreateSubjectDto createSubjectDto, User user) {
        return DisplaySubjectDto.from(subjectService.save(createSubjectDto.toSubject()));
    }

    @Override
    public List<DisplaySubjectDto> searchSubjects(String keyword) {
        return DisplaySubjectDto.from(subjectService.searchSubjects(keyword));
    }

}
