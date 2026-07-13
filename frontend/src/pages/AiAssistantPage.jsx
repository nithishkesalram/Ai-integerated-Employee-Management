import AutoAwesomeIcon from '@mui/icons-material/AutoAwesome';
import CloudUploadIcon from '@mui/icons-material/CloudUpload';
import DescriptionIcon from '@mui/icons-material/Description';
import EmailIcon from '@mui/icons-material/Email';
import FindInPageIcon from '@mui/icons-material/FindInPage';
import HubIcon from '@mui/icons-material/Hub';
import RateReviewIcon from '@mui/icons-material/RateReview';
import SearchIcon from '@mui/icons-material/Search';
import SendIcon from '@mui/icons-material/Send';
import SmartToyIcon from '@mui/icons-material/SmartToy';
import {
  Alert,
  Box,
  Button,
  Card,
  CardContent,
  Chip,
  Divider,
  LinearProgress,
  MenuItem,
  Stack,
  Tab,
  Tabs,
  TextField,
  Typography,
} from '@mui/material';
import { useCallback, useEffect, useState } from 'react';
import { api, apiError } from '../api/client.js';

export default function AiAssistantPage() {
  const [tab, setTab] = useState('chat');
  const [employees, setEmployees] = useState([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    api
      .get('/employees', { params: { size: 100, sort: 'firstName,asc' } })
      .then(({ data }) => setEmployees(data.content || []))
      .catch((err) => setError(apiError(err)));
  }, []);

  return (
    <Box className="page-grid">
      <Box>
        <Typography variant="h4">AI Assistant</Typography>
        <Typography color="text.secondary">Ask questions, find skill matches, write reviews, and draft HR emails.</Typography>
      </Box>

      {error && <Alert severity="error" onClose={() => setError('')}>{error}</Alert>}
      {loading && <LinearProgress />}

      <Card sx={{ borderRadius: 1 }}>
        <CardContent>
          <Tabs value={tab} onChange={(_, value) => setTab(value)} variant="scrollable" allowScrollButtonsMobile>
            <Tab value="chat" icon={<SmartToyIcon />} iconPosition="start" label="Chat" />
            <Tab value="search" icon={<FindInPageIcon />} iconPosition="start" label="Skill Search" />
            <Tab value="review" icon={<RateReviewIcon />} iconPosition="start" label="Review" />
            <Tab value="email" icon={<EmailIcon />} iconPosition="start" label="Email" />
            <Tab value="rag" icon={<DescriptionIcon />} iconPosition="start" label="RAG" />
            <Tab value="mcp" icon={<HubIcon />} iconPosition="start" label="MCP Tools" />
          </Tabs>
          <Divider sx={{ my: 2 }} />
          {tab === 'chat' && <ChatPanel setError={setError} setLoading={setLoading} />}
          {tab === 'search' && <SearchPanel setError={setError} setLoading={setLoading} />}
          {tab === 'review' && <ReviewPanel employees={employees} setError={setError} setLoading={setLoading} />}
          {tab === 'email' && <EmailPanel setError={setError} setLoading={setLoading} />}
          {tab === 'rag' && <RagPanel setError={setError} setLoading={setLoading} />}
          {tab === 'mcp' && <McpPanel setError={setError} setLoading={setLoading} />}
        </CardContent>
      </Card>
    </Box>
  );
}

function ChatPanel({ setError, setLoading }) {
  const [question, setQuestion] = useState('Who is best for a Spring Boot and MySQL backend task?');
  const [answer, setAnswer] = useState('');
  const [matches, setMatches] = useState([]);

  async function ask(event) {
    event.preventDefault();
    setLoading(true);
    setError('');
    try {
      const { data } = await api.post('/ai/chat', { question });
      setAnswer(data.answer);
      setMatches(data.retrievedEmployees || []);
    } catch (err) {
      setError(apiError(err));
    } finally {
      setLoading(false);
    }
  }

  return (
    <Box component="form" onSubmit={ask} className="page-grid">
      <TextField label="Question" value={question} onChange={(event) => setQuestion(event.target.value)} multiline minRows={3} required />
      <Button type="submit" variant="contained" startIcon={<SendIcon />} sx={{ justifySelf: 'start' }}>
        Ask
      </Button>
      {answer && (
        <ResultBlock icon={<AutoAwesomeIcon />} title="Answer">
          <Typography sx={{ whiteSpace: 'pre-line' }}>{answer}</Typography>
        </ResultBlock>
      )}
      <MatchList matches={matches} />
    </Box>
  );
}

function SearchPanel({ setError, setLoading }) {
  const [query, setQuery] = useState('React developer with Material UI and API integration');
  const [response, setResponse] = useState(null);

  async function search(event) {
    event.preventDefault();
    setLoading(true);
    setError('');
    try {
      const { data } = await api.post('/ai/semantic-search', { query, limit: 8 });
      setResponse(data);
    } catch (err) {
      setError(apiError(err));
    } finally {
      setLoading(false);
    }
  }

  return (
    <Box component="form" onSubmit={search} className="page-grid">
      <TextField
        label="Search Query"
        value={query}
        onChange={(event) => setQuery(event.target.value)}
        InputProps={{
          startAdornment: <SearchIcon sx={{ mr: 1, color: 'text.secondary' }} />,
        }}
        required
      />
      <Button type="submit" variant="contained" startIcon={<SearchIcon />} sx={{ justifySelf: 'start' }}>
        Search
      </Button>
      {response && (
        <Typography variant="body2" color="text.secondary">
          Embeddings used: {response.embeddingsUsed ? 'Yes' : 'Fallback lexical scoring'}
        </Typography>
      )}
      <MatchList matches={response?.matches || []} />
    </Box>
  );
}

function ReviewPanel({ employees, setError, setLoading }) {
  const [form, setForm] = useState({
    employeeId: '',
    reviewPeriod: 'Q2 2026',
    achievements: 'Delivered stable employee CRUD APIs, improved dashboard usability, and mentored juniors.',
    improvementAreas: 'Can improve documentation speed and cross-team status updates.',
    goals: 'Own a production release and lead one AI-backed workflow.',
  });
  const [review, setReview] = useState('');

  function update(field, value) {
    setForm((current) => ({ ...current, [field]: value }));
  }

  async function generate(event) {
    event.preventDefault();
    setLoading(true);
    setError('');
    try {
      const { data } = await api.post('/ai/performance-review', { ...form, employeeId: Number(form.employeeId) });
      setReview(data.review);
    } catch (err) {
      setError(apiError(err));
    } finally {
      setLoading(false);
    }
  }

  return (
    <Box component="form" onSubmit={generate} className="page-grid">
      <Box className="form-grid">
        <TextField select label="Employee" value={form.employeeId} onChange={(event) => update('employeeId', event.target.value)} required>
          {employees.map((employee) => (
            <MenuItem key={employee.id} value={employee.id}>
              {employee.fullName} - {employee.jobTitle}
            </MenuItem>
          ))}
        </TextField>
        <TextField label="Review Period" value={form.reviewPeriod} onChange={(event) => update('reviewPeriod', event.target.value)} />
        <TextField className="full-width" label="Achievements" value={form.achievements} onChange={(event) => update('achievements', event.target.value)} multiline minRows={3} required />
        <TextField className="full-width" label="Improvement Areas" value={form.improvementAreas} onChange={(event) => update('improvementAreas', event.target.value)} multiline minRows={2} />
        <TextField className="full-width" label="Goals" value={form.goals} onChange={(event) => update('goals', event.target.value)} multiline minRows={2} />
      </Box>
      <Button type="submit" variant="contained" startIcon={<RateReviewIcon />} sx={{ justifySelf: 'start' }}>
        Generate
      </Button>
      {review && (
        <ResultBlock icon={<RateReviewIcon />} title="Generated Review">
          <Typography sx={{ whiteSpace: 'pre-line' }}>{review}</Typography>
        </ResultBlock>
      )}
    </Box>
  );
}

function EmailPanel({ setError, setLoading }) {
  const [form, setForm] = useState({
    purpose: 'Interview invitation',
    recipientName: 'Candidate',
    tone: 'warm and professional',
    context: 'Invite the candidate for a Java Spring Boot developer interview next week. Mention that the role involves REST APIs, MySQL, JWT, and AI integrations.',
  });
  const [email, setEmail] = useState(null);

  function update(field, value) {
    setForm((current) => ({ ...current, [field]: value }));
  }

  async function generate(event) {
    event.preventDefault();
    setLoading(true);
    setError('');
    try {
      const { data } = await api.post('/ai/email', form);
      setEmail(data);
    } catch (err) {
      setError(apiError(err));
    } finally {
      setLoading(false);
    }
  }

  return (
    <Box component="form" onSubmit={generate} className="page-grid">
      <Box className="form-grid">
        <TextField label="Purpose" value={form.purpose} onChange={(event) => update('purpose', event.target.value)} required />
        <TextField label="Recipient" value={form.recipientName} onChange={(event) => update('recipientName', event.target.value)} />
        <TextField label="Tone" value={form.tone} onChange={(event) => update('tone', event.target.value)} className="full-width" />
        <TextField className="full-width" label="Context" value={form.context} onChange={(event) => update('context', event.target.value)} multiline minRows={4} required />
      </Box>
      <Button type="submit" variant="contained" startIcon={<EmailIcon />} sx={{ justifySelf: 'start' }}>
        Draft
      </Button>
      {email && (
        <ResultBlock icon={<EmailIcon />} title={email.subject}>
          <Typography sx={{ whiteSpace: 'pre-line' }}>{email.body}</Typography>
        </ResultBlock>
      )}
    </Box>
  );
}

function RagPanel({ setError, setLoading }) {
  const [documents, setDocuments] = useState([]);
  const [question, setQuestion] = useState('What does the uploaded knowledge base say about RAG or MCP?');
  const [answer, setAnswer] = useState('');
  const [sources, setSources] = useState([]);

  const loadDocuments = useCallback(async () => {
    try {
      const { data } = await api.get('/rag/documents');
      setDocuments(data || []);
    } catch (err) {
      setError(apiError(err));
    }
  }, [setError]);

  useEffect(() => {
    loadDocuments();
  }, [loadDocuments]);

  async function uploadDocument(file) {
    if (!file) {
      return;
    }
    setLoading(true);
    setError('');
    const body = new FormData();
    body.append('file', file);
    try {
      await api.post('/rag/documents', body, {
        headers: { 'Content-Type': 'multipart/form-data' },
      });
      loadDocuments();
    } catch (err) {
      setError(apiError(err));
    } finally {
      setLoading(false);
    }
  }

  async function deleteDocument(id) {
    try {
      await api.delete(`/rag/documents/${id}`);
      loadDocuments();
    } catch (err) {
      setError(apiError(err));
    }
  }

  async function ask(event) {
    event.preventDefault();
    setLoading(true);
    setError('');
    try {
      const { data } = await api.post('/rag/chat', { question, limit: 5 });
      setAnswer(data.answer);
      setSources(data.sources || []);
    } catch (err) {
      setError(apiError(err));
    } finally {
      setLoading(false);
    }
  }

  return (
    <Box className="page-grid">
      <Stack direction={{ xs: 'column', sm: 'row' }} spacing={1.5} alignItems={{ sm: 'center' }}>
        <Button variant="outlined" component="label" startIcon={<CloudUploadIcon />}>
          Upload
          <input hidden type="file" accept=".txt,.md,text/plain,text/markdown" onChange={(event) => uploadDocument(event.target.files?.[0])} />
        </Button>
        <Stack direction="row" gap={1} flexWrap="wrap">
          {documents.map((document) => (
            <Chip
              key={document.id}
              icon={<DescriptionIcon />}
              label={`${document.title} (${document.chunkCount})`}
              onDelete={() => deleteDocument(document.id)}
              variant="outlined"
            />
          ))}
        </Stack>
      </Stack>

      <Box component="form" onSubmit={ask} className="page-grid">
        <TextField label="Question" value={question} onChange={(event) => setQuestion(event.target.value)} multiline minRows={3} required />
        <Button type="submit" variant="contained" startIcon={<SendIcon />} sx={{ justifySelf: 'start' }}>
          Ask RAG
        </Button>
      </Box>

      {answer && (
        <ResultBlock icon={<AutoAwesomeIcon />} title="RAG Answer">
          <Typography sx={{ whiteSpace: 'pre-line' }}>{answer}</Typography>
        </ResultBlock>
      )}

      {sources.length > 0 && (
        <Stack spacing={1}>
          {sources.map((source) => (
            <Box key={`${source.documentId}-${source.chunkIndex}`} sx={{ border: '1px solid #e2e6ef', borderRadius: 1, p: 1.5, bgcolor: '#fbfcfe' }}>
              <Stack direction="row" spacing={1} alignItems="center" justifyContent="space-between">
                <Typography fontWeight={800}>{source.title}</Typography>
                <Chip size="small" label={`Score ${source.score}`} color="primary" variant="outlined" />
              </Stack>
              <Typography variant="body2" color="text.secondary" sx={{ mt: 0.75 }}>
                Chunk {source.chunkIndex}
              </Typography>
              <Typography variant="body2" sx={{ mt: 0.75 }}>
                {source.preview}
              </Typography>
            </Box>
          ))}
        </Stack>
      )}
    </Box>
  );
}

function McpPanel({ setError, setLoading }) {
  const [tools, setTools] = useState([]);
  const [selectedTool, setSelectedTool] = useState('');
  const [argumentsText, setArgumentsText] = useState('{}');
  const [result, setResult] = useState('');

  useEffect(() => {
    api
      .get('/mcp/tools')
      .then(({ data }) => {
        setTools(data || []);
        if (data?.[0]) {
          setSelectedTool(data[0].name);
          setArgumentsText(defaultArguments(data[0].name));
        }
      })
      .catch((err) => setError(apiError(err)));
  }, [setError]);

  function chooseTool(toolName) {
    setSelectedTool(toolName);
    setArgumentsText(defaultArguments(toolName));
    setResult('');
  }

  async function callTool(event) {
    event.preventDefault();
    setLoading(true);
    setError('');
    try {
      const parsedArguments = argumentsText.trim() ? JSON.parse(argumentsText) : {};
      const { data } = await api.post(`/mcp/tools/${selectedTool}/call`, { arguments: parsedArguments });
      setResult(JSON.stringify(data.result, null, 2));
    } catch (err) {
      setError(err instanceof SyntaxError ? 'Arguments must be valid JSON' : apiError(err));
    } finally {
      setLoading(false);
    }
  }

  return (
    <Box component="form" onSubmit={callTool} className="page-grid">
      <Box className="form-grid">
        <TextField select label="Tool" value={selectedTool} onChange={(event) => chooseTool(event.target.value)} required>
          {tools.map((tool) => (
            <MenuItem key={tool.name} value={tool.name}>
              {tool.name}
            </MenuItem>
          ))}
        </TextField>
        <TextField className="full-width" label="Arguments JSON" value={argumentsText} onChange={(event) => setArgumentsText(event.target.value)} multiline minRows={5} required />
      </Box>
      <Button type="submit" variant="contained" startIcon={<HubIcon />} sx={{ justifySelf: 'start' }}>
        Call Tool
      </Button>
      {selectedTool && (
        <Typography variant="body2" color="text.secondary">
          {tools.find((tool) => tool.name === selectedTool)?.description}
        </Typography>
      )}
      {result && (
        <Box component="pre" sx={{ m: 0, p: 2, border: '1px solid #e2e6ef', borderRadius: 1, bgcolor: '#0f172a', color: '#e5e7eb', overflow: 'auto', fontSize: 13 }}>
          {result}
        </Box>
      )}
    </Box>
  );
}

function defaultArguments(toolName) {
  if (toolName === 'employee.search') {
    return JSON.stringify({ query: 'Spring Boot developer', limit: 5 }, null, 2);
  }
  if (toolName === 'rag.ask') {
    return JSON.stringify({ question: 'What does the knowledge base say about RAG?', limit: 5 }, null, 2);
  }
  return '{}';
}

function MatchList({ matches }) {
  if (!matches?.length) {
    return null;
  }
  return (
    <Stack spacing={1.5}>
      {matches.map((match) => (
        <Card key={match.employee.id} sx={{ borderRadius: 1, bgcolor: '#fbfcfe' }}>
          <CardContent>
            <Stack direction={{ xs: 'column', sm: 'row' }} spacing={1} justifyContent="space-between">
              <Box>
                <Typography fontWeight={800}>{match.employee.fullName}</Typography>
                <Typography variant="body2" color="text.secondary">
                  {match.employee.jobTitle} - {match.employee.department}
                </Typography>
              </Box>
              <Chip label={`Score ${match.score}`} color="primary" variant="outlined" />
            </Stack>
            <Typography variant="body2" sx={{ mt: 1 }}>
              {match.reason}
            </Typography>
            <Stack direction="row" gap={0.75} flexWrap="wrap" sx={{ mt: 1 }}>
              {(match.employee.skills || []).map((skill) => (
                <Chip key={skill} size="small" label={skill} />
              ))}
            </Stack>
          </CardContent>
        </Card>
      ))}
    </Stack>
  );
}

function ResultBlock({ icon, title, children }) {
  return (
    <Card sx={{ borderRadius: 1, bgcolor: '#fbfcfe' }}>
      <CardContent>
        <Stack direction="row" spacing={1} alignItems="center" sx={{ mb: 1 }}>
          {icon}
          <Typography variant="h6">{title}</Typography>
        </Stack>
        {children}
      </CardContent>
    </Card>
  );
}
