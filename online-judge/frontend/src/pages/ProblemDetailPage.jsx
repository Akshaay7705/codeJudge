import { useState, useEffect, useRef } from 'react';
import { useParams } from 'react-router-dom';
import Editor from '@monaco-editor/react';
import { problemApi, submissionApi } from '../api/client';
import { useAuth } from '../context/AuthContext';

const LANGUAGE_CONFIG = {
  java: { label: 'Java', monacoLang: 'java', template: 'import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        // Your code here\n        \n    }\n}\n' },
  python: { label: 'Python', monacoLang: 'python', template: '# Read input and solve\nimport sys\ninput_data = sys.stdin.read().strip().split("\\n")\n\n# Your code here\n' },
  cpp: { label: 'C++', monacoLang: 'cpp', template: '#include <bits/stdc++.h>\nusing namespace std;\n\nint main() {\n    // Your code here\n    \n    return 0;\n}\n' },
};

export default function ProblemDetailPage() {
  const { id } = useParams();
  const { user, isAuthenticated } = useAuth();
  const [problem, setProblem] = useState(null);
  const [language, setLanguage] = useState('java');
  const [code, setCode] = useState(LANGUAGE_CONFIG.java.template);
  const [submitting, setSubmitting] = useState(false);
  const [result, setResult] = useState(null);
  const [polling, setPolling] = useState(false);
  const pollRef = useRef(null);

  useEffect(() => {
    problemApi.getById(id).then(r => setProblem(r.data)).catch(console.error);
    return () => { if (pollRef.current) clearInterval(pollRef.current); };
  }, [id]);

  const handleLanguageChange = (lang) => {
    setLanguage(lang);
    setCode(LANGUAGE_CONFIG[lang].template);
  };

  const handleSubmit = async () => {
    if (!isAuthenticated) { alert('Please login to submit'); return; }
    setSubmitting(true);
    setResult(null);
    try {
      const { data } = await submissionApi.submit({ problemId: parseInt(id), language, code });
      setResult(data);
      setPolling(true);
      pollRef.current = setInterval(async () => {
        try {
          const { data: updated } = await submissionApi.getById(data.id);
          setResult(updated);
          if (updated.status !== 'PENDING' && updated.status !== 'RUNNING') {
            clearInterval(pollRef.current);
            setPolling(false);
            setSubmitting(false);
          }
        } catch { clearInterval(pollRef.current); setPolling(false); setSubmitting(false); }
      }, 2000);
    } catch (err) {
      setResult({ status: 'ERROR', errorMessage: err.response?.data?.message || 'Submission failed' });
      setSubmitting(false);
    }
  };

  const getStatusClass = (s) => {
    if (s === 'ACCEPTED') return 'accepted';
    if (s === 'WRONG_ANSWER') return 'wrong';
    if (s === 'TIME_LIMIT_EXCEEDED') return 'tle';
    if (s === 'PENDING' || s === 'RUNNING') return 'pending';
    return 'error';
  };

  const formatStatus = (s) => s?.replace(/_/g, ' ') || '';

  if (!problem) return <div className="loading-container"><div className="spinner" /> Loading problem...</div>;

  const diffCls = problem.difficulty === 'EASY' ? 'badge-easy' : problem.difficulty === 'MEDIUM' ? 'badge-medium' : 'badge-hard';

  return (
    <div className="split-layout" style={{padding:'1rem'}}>
      <div className="split-left">
        <div style={{marginBottom:'1rem'}}>
          <div style={{display:'flex',alignItems:'center',gap:'0.75rem',marginBottom:'0.5rem'}}>
            <h1 style={{fontSize:'1.5rem',fontWeight:800}}>{problem.title}</h1>
            <span className={`badge ${diffCls}`}>{problem.difficulty}</span>
          </div>
          <div style={{display:'flex',gap:'1.5rem',fontSize:'0.8rem',color:'var(--text-muted)'}}>
            <span>⏱ {problem.timeLimitMs}ms</span>
            <span>💾 {problem.memoryLimitMb}MB</span>
            <span>📋 {problem.totalTestCases} test cases</span>
          </div>
        </div>

        <div style={{color:'var(--text-secondary)',lineHeight:1.8,whiteSpace:'pre-wrap'}}>{problem.description}</div>

        {problem.inputFormat && (
          <div style={{marginTop:'1.5rem'}}>
            <h3 style={{fontSize:'0.9rem',fontWeight:600,marginBottom:'0.5rem',color:'var(--text-primary)'}}>Input Format</h3>
            <p style={{color:'var(--text-secondary)',fontSize:'0.9rem'}}>{problem.inputFormat}</p>
          </div>
        )}
        {problem.outputFormat && (
          <div style={{marginTop:'1rem'}}>
            <h3 style={{fontSize:'0.9rem',fontWeight:600,marginBottom:'0.5rem',color:'var(--text-primary)'}}>Output Format</h3>
            <p style={{color:'var(--text-secondary)',fontSize:'0.9rem'}}>{problem.outputFormat}</p>
          </div>
        )}
        {problem.constraints && (
          <div style={{marginTop:'1rem'}}>
            <h3 style={{fontSize:'0.9rem',fontWeight:600,marginBottom:'0.5rem',color:'var(--text-primary)'}}>Constraints</h3>
            <pre style={{color:'var(--text-muted)',fontSize:'0.85rem',fontFamily:'var(--font-mono)'}}>{problem.constraints}</pre>
          </div>
        )}

        {problem.sampleTestCases?.length > 0 && (
          <div style={{marginTop:'1.5rem'}}>
            <h3 style={{fontSize:'0.9rem',fontWeight:600,marginBottom:'0.75rem',color:'var(--text-primary)'}}>Sample Test Cases</h3>
            {problem.sampleTestCases.map((tc, i) => (
              <div key={tc.id} style={{marginBottom:'1rem',background:'var(--bg-secondary)',borderRadius:'var(--radius-md)',padding:'1rem',border:'1px solid var(--border-color)'}}>
                <div style={{fontSize:'0.75rem',fontWeight:600,color:'var(--text-muted)',marginBottom:'0.5rem'}}>Example {i+1}</div>
                <div style={{display:'grid',gridTemplateColumns:'1fr 1fr',gap:'1rem'}}>
                  <div>
                    <div style={{fontSize:'0.7rem',color:'var(--text-muted)',marginBottom:'0.25rem'}}>INPUT</div>
                    <pre style={{fontFamily:'var(--font-mono)',fontSize:'0.85rem',color:'var(--text-primary)'}}>{tc.input}</pre>
                  </div>
                  <div>
                    <div style={{fontSize:'0.7rem',color:'var(--text-muted)',marginBottom:'0.25rem'}}>OUTPUT</div>
                    <pre style={{fontFamily:'var(--font-mono)',fontSize:'0.85rem',color:'var(--accent-green)'}}>{tc.expectedOutput}</pre>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      <div className="split-right">
        <div className="editor-container" style={{flex:1,display:'flex',flexDirection:'column'}}>
          <div className="editor-toolbar">
            <div className="language-selector">
              {Object.entries(LANGUAGE_CONFIG).map(([key, cfg]) => (
                <button key={key} className={language === key ? 'active' : ''} onClick={() => handleLanguageChange(key)}>{cfg.label}</button>
              ))}
            </div>
            <button className="btn btn-primary" onClick={handleSubmit} disabled={submitting}>
              {submitting ? <><span className="spinner" style={{width:16,height:16}} /> Running...</> : '▶ Submit'}
            </button>
          </div>
          <div style={{flex:1,minHeight:400}}>
            <Editor height="100%" language={LANGUAGE_CONFIG[language].monacoLang} theme="vs-dark" value={code}
              onChange={(v) => setCode(v || '')} options={{ fontSize: 14, minimap: { enabled: false }, fontFamily: "'JetBrains Mono', monospace", lineHeight: 22, padding: { top: 16 }, scrollBeyondLastLine: false }} />
          </div>
        </div>

        {result && (
          <div className="result-panel">
            <div className="result-header">
              <span className={`result-status ${getStatusClass(result.status)} ${polling ? 'animate-pulse' : ''}`}>
                {polling ? '⏳ ' : result.status === 'ACCEPTED' ? '✅ ' : '❌ '}
                {formatStatus(result.status)}
              </span>
            </div>
            <div className="result-body">
              <div className="result-meta">
                {result.runtimeMs != null && <div className="result-meta-item"><span className="label">Runtime</span><span className="value">{result.runtimeMs} ms</span></div>}
                {result.testCasesPassed != null && <div className="result-meta-item"><span className="label">Test Cases</span><span className="value">{result.testCasesPassed}/{result.totalTestCases}</span></div>}
              </div>
              {result.errorMessage && <pre style={{marginTop:'1rem',padding:'1rem',background:'var(--bg-primary)',borderRadius:'var(--radius-md)',color:'var(--accent-red)',fontSize:'0.8rem',fontFamily:'var(--font-mono)',overflow:'auto',maxHeight:200}}>{result.errorMessage}</pre>}
              {result.output && <pre style={{marginTop:'1rem',padding:'1rem',background:'var(--bg-primary)',borderRadius:'var(--radius-md)',color:'var(--text-secondary)',fontSize:'0.8rem',fontFamily:'var(--font-mono)',overflow:'auto',maxHeight:200}}>{result.output}</pre>}
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
