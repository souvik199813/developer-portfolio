import { PORTFOLIO_PROFILE as person } from '../../core/constants/portfolio.constants';
import { ACHIEVEMENTS, BLOG_ARTICLES, CERTIFICATIONS, EDUCATION, EXPERIENCE, LANGUAGES, PROFESSIONAL_SUMMARY, PROJECTS, SKILLS } from '../../core/constants/portfolio-content.constants';
import { Module } from './admin-schema';

export type Status = 'draft' | 'published' | 'archived' | 'new' | 'read' | 'replied' | 'spam';
export type Values = Record<string, string | boolean>;
export interface RecordItem {
  id: string;
  title: string;
  status: Status;
  values: Values;
  updated: string;
  published?: string;
}
export type Records = Record<Module, RecordItem[]>;
const seededAt = '2026-12-01T00:00:00Z';

export function seedRecords(): Records {
  const item = (id: string, title: string, values: Values, status: Status = 'published'): RecordItem => ({
    id, title, values, status, updated: seededAt, published: status === 'published' ? seededAt : undefined
  });
  const categories = ['Backend', 'Frontend', 'Database', 'Backend', 'Tools', 'DevOps', 'Engineering'];
  return {
    profile: [item('profile', person.fullName, {
      title: person.fullName, designation: person.professionalTitle, intro: person.description, summary: PROFESSIONAL_SUMMARY,
      location: person.location, email: person.email, github: person.githubUrl, linkedin: person.linkedinUrl ?? '',
      languages: LANGUAGES.join('\n')
    })],
    skills: SKILLS.flatMap((group, index) => group.technologies.map((name, position) =>
      item('skill-' + index + '-' + position, name, { category: categories[index], group: group.name }))),
    experience: EXPERIENCE.map(role => {
      const [company, location = ''] = role.organization.split(' · ');
      return item(role.id, role.title, { company, location, period: role.period, responsibilities: role.description });
    }),
    projects: PROJECTS.map(project => item(project.id, project.title, {
      slug: project.id, category: project.category, description: project.description, overview: project.overview,
      responsibilities: project.contributions.join('\n'), technologies: project.technologies.join('\n'), featured: project.featured
    })),
    education: EDUCATION.map(entry => item(entry.id, entry.qualification, { ...entry })),
    certifications: CERTIFICATIONS.map(entry => item(entry.id, entry.title, { issuer: entry.issuer, period: entry.date })),
    achievements: ACHIEVEMENTS.map(entry => item(entry.id, entry.title, { description: entry.description })),
    blog: BLOG_ARTICLES.map(article => item(article.id, article.title, {
      slug: article.id, category: article.category, summary: article.summary,
      markdown: article.sections.map(section => '## ' + section.heading + '\n\n' + section.body).join('\n\n') +
        (article.code ? '\n\n' + '\x60\x60\x60typescript\n' + article.code + '\n\x60\x60\x60' : '')
    }, 'draft')),
    resume: [],
    media: [],
    messages: [item('message-1', 'Example collaboration inquiry', {
      received: seededAt, sender: 'Demo visitor', email: 'visitor@example.com', description: 'I would like to discuss a sample project.'
    }, 'new')],
    settings: [item('settings', 'Developer Portfolio', { tagline: person.professionalTitle, theme: 'System', email: person.email, github: person.githubUrl })]
  };
}
