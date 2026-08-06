package com.syamxm.cvapi.ats;

final class AtsTextRenderer {

    private AtsTextRenderer() {
    }

    static String render(AtsDocument doc) {
        StringBuilder out = new StringBuilder();

        line(out, doc.name());
        line(out, doc.title());
        line(out, doc.contactLine());
        line(out, doc.linksLine());

        heading(out, "SUMMARY");
        line(out, doc.summary());

        heading(out, "PROJECTS");
        doc.projects().forEach(work -> {
            line(out, work.status() != null
                    ? work.name() + " (" + work.status() + ")"
                    : work.name());
            if (work.technologies() != null && !work.technologies().isBlank()) {
                line(out, "Technologies: " + work.technologies());
            }
            bullet(out, work.description());
            if (work.githubUrl() != null) {
                bullet(out, "GitHub: " + work.githubUrl());
            }
            if (work.demoUrl() != null) {
                bullet(out, "Live demo: " + work.demoUrl());
            }
            out.append('\n');
        });

        heading(out, "EXPERIENCE");
        doc.experience().forEach(job -> {
            line(out, job.role());
            line(out, job.companyLine());
            line(out, job.dateLine());
            job.bullets().forEach(text -> bullet(out, text));
            out.append('\n');
        });

        heading(out, "EDUCATION");
        doc.education().forEach(study -> {
            line(out, study.institution());
            line(out, study.degreeLine());
            line(out, study.dateLine());
            study.achievements().forEach(text -> bullet(out, text));
            out.append('\n');
        });

        heading(out, "SKILLS");
        doc.skillGroups().forEach(group -> line(out, group.category() + ": " + group.names()));

        if (!doc.awards().isEmpty()) {
            heading(out, "AWARDS");
            doc.awards().forEach(honor -> {
                line(out, honor.title());
                line(out, honor.description());
            });
        }

        heading(out, "LANGUAGES");
        doc.languages().forEach(language -> bullet(out, language));

        return out.toString();
    }

    private static void heading(StringBuilder out, String title) {
        out.append('\n').append(title).append('\n').append('\n');
    }

    private static void bullet(StringBuilder out, String value) {
        line(out, value == null ? null : "- " + value);
    }

    private static void line(StringBuilder out, String value) {
        if (value != null && !value.isBlank()) {
            out.append(value).append('\n');
        }
    }
}
