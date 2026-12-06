package data_access;

import entity.Resume;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import use_case.resume.create_resume.CreateResumeDataAccessInterface;
import use_case.resume.delete_resume.DeleteResumeDataAccessInterface;
import use_case.resume.import_resume.ImportResumeDataAccessInterface;
import use_case.resume.view_resume.ViewResumeDataAccessInterface;

/**
 * In-memory implementation of the DAO for storing resume data. This implementation does
 * NOT persist data between runs of the program; see FileResumeDataAccess for the persisted one.
 */
public class InMemoryResumeDataAccessObject
    implements CreateResumeDataAccessInterface,
    ImportResumeDataAccessInterface,
    DeleteResumeDataAccessInterface,
    ViewResumeDataAccessInterface {

  private final Map<String, Resume> resumes = new LinkedHashMap<>();

  @Override
  public void save(Resume resume) {
    resumes.put(resume.getId(), resume);
  }

  @Override
  public Optional<Resume> findById(String id) {
    return Optional.ofNullable(resumes.get(id));
  }

  @Override
  public List<Resume> findAllByOwner(String ownerId) {
    List<Resume> owned = new ArrayList<>();
    for (Resume resume : resumes.values()) {
      if (resume.getOwner().getUserId().equals(ownerId)) {
        owned.add(resume);
      }
    }
    return owned;
  }

  @Override
  public void delete(String id) {
    resumes.remove(id);
  }
}