import React, { useState } from 'react';
import './App.css';

export default function App() {
  // Analysis State
  const [file, setFile] = useState(null);
  const [targetRole, setTargetRole] = useState('');
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');
  
  // Chat State
  const [chatMessage, setChatMessage] = useState('');
  const [chatHistory, setChatHistory] = useState([]);
  const [chatLoading, setChatLoading] = useState(false);

  const handleFileChange = (e) => {
    const selectedFile = e.target.files?.[0];
    if (selectedFile && selectedFile.type === 'application/pdf') {
      setFile(selectedFile);
      setError('');
    } else {
      setFile(null);
      setError('Please select a valid PDF file.');
    }
  };

  const handleAnalyze = async (e) => {
    e.preventDefault();
    
    if (!file || !targetRole.trim()) {
      setError('Please upload a PDF and enter a target role.');
      return;
    }

    setLoading(true);
    setError('');
    setChatHistory([]); // Reset chat for new analysis
    
    try {
      const formData = new FormData();
      formData.append('file', file);
      formData.append('targetRole', targetRole);

      const response = await fetch('http://localhost:8080/api/career/analyze', {
        method: 'POST',
        body: formData,
      });

      if (!response.ok) {
        throw new Error('Analysis failed');
      }

      const data = await response.json();
      setResult(data);
    } catch (err) {
      setError('Failed to analyze resume: ' + err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleSendMessage = async (e) => {
    e.preventDefault();
    if (!chatMessage.trim() || !result) return;

    const userText = chatMessage;
    setChatMessage('');
    setChatHistory(prev => [...prev, { role: 'user', text: userText }]);
    setChatLoading(true);

    try {
      const response = await fetch('http://localhost:8080/api/career/chat', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          message: userText,
          context: JSON.stringify(result),
        }),
      });

      const data = await response.json();
      if (response.ok) {
        setChatHistory(prev => [...prev, { role: 'assistant', text: data.reply }]);
      } else {
        throw new Error(data.error || 'Failed to get response');
      }
    } catch (err) {
      setChatHistory(prev => [...prev, { role: 'assistant', text: 'Error: Could not connect to assistant.' }]);
    } finally {
      setChatLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-slate-950 text-white">
      {/* Header */}
      <header className="bg-gradient-to-r from-slate-900 to-slate-800 border-b border-slate-700 px-8 py-6">
        <h1 className="text-4xl font-bold text-teal-400">Career Intelligence Platform</h1>
        <p className="text-slate-400 mt-2">Upload your resume and discover your career potential</p>
      </header>

      <main className="max-w-7xl mx-auto p-8">
        {/* Upload Section */}
        {!result ? (
          <div className="bg-slate-900 border border-slate-700 rounded-lg p-8 max-w-2xl mx-auto">
            <h2 className="text-2xl font-bold text-white mb-6">Analyze Your Resume</h2>
            
            <form onSubmit={handleAnalyze} className="space-y-4">
              {/* File Input */}
              <div>
                <label className="block text-sm font-medium text-slate-300 mb-2">
                  Upload PDF Resume
                </label>
                <input
                  type="file"
                  accept=".pdf"
                  onChange={handleFileChange}
                  className="w-full px-4 py-2 bg-slate-800 border border-slate-600 rounded text-white focus:outline-none focus:border-teal-500"
                />
                {file && <p className="text-teal-400 text-sm mt-2">✓ {file.name} selected</p>}
              </div>

              {/* Target Role Input */}
              <div>
                <label className="block text-sm font-medium text-slate-300 mb-2">
                  Target Role
                </label>
                <input
                  type="text"
                  value={targetRole}
                  onChange={(e) => setTargetRole(e.target.value)}
                  placeholder="e.g., Senior Backend Engineer"
                  className="w-full px-4 py-2 bg-slate-800 border border-slate-600 rounded text-white focus:outline-none focus:border-teal-500"
                />
              </div>

              {/* Error Message */}
              {error && <p className="text-red-400 text-sm">{error}</p>}

              {/* Submit Button */}
              <button
                type="submit"
                disabled={loading}
                className="w-full bg-teal-600 hover:bg-teal-700 disabled:bg-slate-600 text-white font-bold py-3 rounded transition"
              >
                {loading ? 'Analyzing...' : 'Analyze Resume'}
              </button>
            </form>
          </div>
        ) : (
          // Results Section
          <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
            {/* Main Results */}
            <div className="lg:col-span-2">
              <div className="bg-slate-900 border border-slate-700 rounded-lg p-6 mb-6">
                <h3 className="text-xl font-bold text-teal-400 mb-4">Analysis Results</h3>
                <div className="bg-slate-800 p-4 rounded text-slate-300 max-h-96 overflow-y-auto">
                  <pre className="whitespace-pre-wrap text-sm">
                    {JSON.stringify(result, null, 2)}
                  </pre>
                </div>
                <button
                  onClick={() => {
                    setResult(null);
                    setFile(null);
                    setTargetRole('');
                    setChatHistory([]);
                  }}
                  className="mt-4 bg-slate-700 hover:bg-slate-600 text-white py-2 px-4 rounded transition"
                >
                  New Analysis
                </button>
              </div>
            </div>

            {/* Chat Assistant */}
            <div className="lg:col-span-1">
              <div className="bg-slate-900 border border-slate-700 rounded-lg p-6 flex flex-col h-96">
                <h3 className="text-lg font-bold text-teal-400 mb-4">Career Assistant</h3>
                
                {/* Chat Messages */}
                <div className="flex-1 overflow-y-auto mb-4 space-y-3 bg-slate-800 p-3 rounded">
                  {chatHistory.length === 0 ? (
                    <p className="text-slate-400 text-sm">Ask me anything about your roadmap, missing skills, or interview readiness.</p>
                  ) : (
                    chatHistory.map((msg, idx) => (
                      <div key={idx} className={`flex ${msg.role === 'user' ? 'justify-end' : 'justify-start'}`}>
                        <div className={`max-w-xs px-3 py-2 rounded text-sm ${
                          msg.role === 'user' 
                            ? 'bg-teal-600 text-white' 
                            : 'bg-slate-700 text-slate-200'
                        }`}>
                          {msg.text}
                        </div>
                      </div>
                    ))
                  )}
                  {chatLoading && (
                    <div className="flex justify-start">
                      <div className="bg-slate-700 text-slate-200 px-3 py-2 rounded text-sm">
                        <span>Thinking</span>
                        <span className="animate-pulse">...</span>
                      </div>
                    </div>
                  )}
                </div>

                {/* Chat Input */}
                <form onSubmit={handleSendMessage} className="flex gap-2">
                  <input
                    type="text"
                    value={chatMessage}
                    onChange={(e) => setChatMessage(e.target.value)}
                    placeholder="Ask a follow-up..."
                    className="flex-1 bg-slate-800 border border-slate-600 rounded px-3 py-2 text-white text-sm focus:outline-none focus:border-teal-500"
                  />
                  <button
                    type="submit"
                    disabled={chatLoading || !chatMessage.trim()}
                    className="bg-teal-600 hover:bg-teal-700 disabled:bg-slate-600 text-white px-3 py-2 rounded transition text-sm"
                  >
                    Send
                  </button>
                </form>
              </div>
            </div>
          </div>
        )}
      </main>
    </div>
  );
}
