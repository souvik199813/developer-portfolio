export interface Field {
  key: string;
  label: string;
  type?: 'textarea' | 'url' | 'email' | 'date' | 'number' | 'checkbox' | 'file';
  required?: boolean;
  choices?: readonly string[];
}

export const contentModules = {
  profile: 'Profile', skills: 'Skills', experience: 'Experience', projects: 'Projects',
  education: 'Education', certifications: 'Certifications', achievements: 'Achievements',
  blog: 'Blog', resume: 'Resume', media: 'Media', messages: 'Messages', settings: 'Settings'
} as const;
export type Module = keyof typeof contentModules;

const field = (key: string, label: string, type?: Field['type'], required = false): Field => ({ key, label, type, required });
const choices = (key: string, label: string, ...options: string[]): Field => ({ key, label, choices: options });
const description = field('description', 'Description', 'textarea');
const featured = field('featured', 'Featured', 'checkbox');
const order = field('order', 'Display order', 'number');
const start = field('start', 'Start date', 'date');
const end = field('end', 'End date', 'date');
const slug = field('slug', 'URL slug');
export const settingsGroups = {
  General: [field('tagline', 'Tagline'), field('logo', 'Logo', 'file'), field('favicon', 'Favicon', 'file')],
  Appearance: [choices('theme', 'Default theme', 'Dark', 'Light', 'System'), field('accent', 'Accent color')],
  Navigation: [field('navigation', 'Menu labels and order', 'textarea')],
  Homepage: [field('homepage', 'Featured content and statistics', 'textarea')],
  Social: [field('github', 'GitHub URL', 'url'), field('linkedin', 'LinkedIn URL', 'url')],
  Contact: [field('email', 'Contact email', 'email'), field('contactForm', 'Enable contact form', 'checkbox')],
  SEO: [field('seoTitle', 'SEO title'), field('description', 'Meta description', 'textarea'), field('keywords', 'Keywords'), field('socialImage', 'Social preview', 'file')],
  Security: [field('remember', 'Allow remembered sessions', 'checkbox')],
  Notifications: [field('notify', 'Contact notifications', 'checkbox'), field('activityNotify', 'Activity notifications', 'checkbox')],
  Publishing: [field('publishing', 'Publishing notes', 'textarea')],
  Maintenance: [field('maintenance', 'Maintenance mode', 'checkbox')],
  Backup: []
} satisfies Record<string, Field[]>;

export const schemas: Record<Module, readonly Field[]> = {
  profile: [field('title', 'Full name', undefined, true), field('designation', 'Professional title', undefined, true),
    field('intro', 'Short introduction', 'textarea'), field('summary', 'Professional summary', 'textarea'),
    field('photo', 'Profile photograph', 'file'), field('location', 'Location'), field('email', 'Email address', 'email'),
    field('phone', 'Phone number'), field('github', 'GitHub URL', 'url'), field('linkedin', 'LinkedIn URL', 'url'),
    field('languages', 'Languages, one per line', 'textarea'), field('available', 'Available for opportunities', 'checkbox'),
    field('objectives', 'Career objectives', 'textarea'), field('showPhone', 'Show phone publicly', 'checkbox')],
  skills: [choices('category', 'Category', 'Backend', 'Frontend', 'Database', 'Caching', 'DevOps', 'Tools', 'Cloud', 'Engineering'),
    choices('level', 'Knowledge level', 'Basic', 'Intermediate', 'Advanced'), description, featured, order],
  experience: [field('company', 'Company', undefined, true), field('logo', 'Company logo', 'file'),
    choices('employment', 'Employment type', 'Full-time', 'Internship', 'Contract'), field('location', 'Location'),
    start, end, field('current', 'Currently working', 'checkbox'), field('period', 'Timeline label'),
    field('responsibilities', 'Responsibilities, one per line', 'textarea'), field('technologies', 'Technologies, one per line', 'textarea'),
    field('achievements', 'Achievements, one per line', 'textarea'), order],
  projects: [slug, field('category', 'Category', undefined, true), field('description', 'Short description', 'textarea', true),
    field('overview', 'Detailed overview', 'textarea'), field('responsibilities', 'Responsibilities, one per line', 'textarea'),
    field('technologies', 'Technologies, one per line', 'textarea'), field('thumbnail', 'Thumbnail', 'file'),
    field('screenshots', 'Screenshots from media library, one URL per line', 'textarea'), field('github', 'GitHub URL', 'url'),
    field('demo', 'Live demo URL', 'url'), start, end, featured, order],
  education: [field('specialization', 'Specialization'), field('institution', 'Institution', undefined, true),
    field('board', 'University or board'), field('startYear', 'Start year', 'number'), field('endYear', 'End year', 'number'),
    field('period', 'Timeline label'), field('grade', 'Grade or CGPA'), field('location', 'Location'), description, order],
  certifications: [field('issuer', 'Issuer', undefined, true), field('issued', 'Issue date', 'date'),
    field('period', 'Completion label'), field('expires', 'Expiration date', 'date'), field('credential', 'Credential ID'),
    field('verification', 'Verification URL', 'url'), field('image', 'Certificate image', 'file'),
    field('document', 'Certificate PDF', 'file'), featured],
  achievements: [field('organization', 'Organization'), field('date', 'Achievement date', 'date'), description,
    choices('category', 'Category', 'Professional', 'Academic', 'Technical'), field('attachment', 'Supporting file', 'file'), featured],
  blog: [slug, field('category', 'Category', undefined, true), field('summary', 'Article summary', 'textarea'),
    field('markdown', 'Article content', 'textarea', true), field('cover', 'Cover image', 'file'), field('tags', 'Tags'),
    field('seoTitle', 'SEO title'), field('metaDescription', 'Meta description', 'textarea'), featured],
  resume: [field('document', 'Resume PDF', 'file', true), field('version', 'Version', undefined, true)],
  media: [field('attachment', 'Image or PDF', 'file', true), choices('category', 'Category', 'Profile', 'Project', 'Certificate', 'Resume', 'Blog', 'Company'),
    field('alt', 'Alternative text')],
  messages: [field('sender', 'Sender'), field('email', 'Email', 'email'), field('description', 'Message', 'textarea'),
    field('starred', 'Starred', 'checkbox')],
  settings: Object.values(settingsGroups).flat()
};
