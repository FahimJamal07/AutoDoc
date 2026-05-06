export interface ReadmeSection {
  id: string;
  title: string;
  content: string;
}

export interface ReadmeDocument {
  id: string;
  projectId: string;
  title: string;
  sections: ReadmeSection[];
  updatedAt?: string;
}
