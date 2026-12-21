//-------------------------- MAIN ----------------------------//
//  Filename	:	MaterialMB.java
//  Purpose		:	UC14.2 Upload Learning Materials (Faculty) and UC14.3 Download Learning Materials (Student).
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import mypack.util.Lang;
import mypack.util.AuditService;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.Part;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.FileStore;

/** UC14.2 Upload Learning Materials (Faculty) and UC14.3 Download Learning Materials (Student). */
@Named("materialMB")
@ViewScoped
public class MaterialMB extends LearningBase {
    @Inject private AuditService audit;
    @EJB private LearningMaterialFacade materials;
    private String title, topic;
    private transient Part file;

    public List<LearningMaterial> getList() { return cls == null || !classOk() ? List.of() : materials.findBy("clazz", cls).stream().sorted(Comparator.comparing(LearningMaterial::getMaterialID).reversed()).toList(); }
    public String upload() {
        if (!auth.hasRole("Faculty") || !classOk()) { msg(false, Lang.t("Please select a class you are teaching")); return null; }
        if (title == null || title.isBlank() || title.length() > 150) { msg(false, Lang.t("The title is required and can have up to 150 characters")); return null; }
        if (topic != null && topic.length() > 100) { msg(false, Lang.t("The topic can have up to 100 characters")); return null; }
        try {
            LearningMaterial m = new LearningMaterial(); m.setClazz(cls); m.setTitle(title.trim()); m.setTopic(topic == null || topic.isBlank() ? null : topic.trim());
            m.setFileUrl(FileStore.save(file)); m.setUploadedBy(meFaculty()); materials.create(m); audit.record(auth.getUser(), "Create", m, m.getTitle());
            title = topic = null; msg(true, Lang.t("Document uploaded"));
        } catch (IllegalArgumentException e) { msg(false, e.getMessage());
        } catch (java.io.IOException e) { msg(false, Lang.t("The file could not be saved, please try again")); }
        return null;
    }
    public String delete(LearningMaterial m) {
        LearningMaterial x = materials.find(m.getMaterialID());
        if (!auth.hasRole("Faculty") || !x.getUploadedBy().equals(meFaculty())) { msg(false, Lang.t("You can only delete documents that you uploaded")); return null; }
        materials.remove(x); audit.record(auth.getUser(), "Delete", x, x.getTitle()); FileStore.delete(x.getFileUrl()); msg(true, Lang.t("Document deleted")); return null;
    }
    public String name(String stored) { return FileStore.displayName(stored); }
    public String getTitle() { return title; } public void setTitle(String v) { title = v; }
    public String getTopic() { return topic; } public void setTopic(String v) { topic = v; }
    public Part getFile() { return file; } public void setFile(Part p) { file = p; }
}
