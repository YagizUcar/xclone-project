import React, { useEffect, useState } from 'react';

function App() {
  const [currentUser, setCurrentUser] = useState(() => {
    const savedUser = localStorage.getItem('currentUser');
    return savedUser ? JSON.parse(savedUser) : null;
  });

  const [isRegistering, setIsRegistering] = useState(false);
  const [username, setUsername] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  
  const [feedItems, setFeedItems] = useState([]);
  const [content, setContent] = useState('');
  const [commentContents, setCommentContents] = useState({});
  const [editingTweetId, setEditingTweetId] = useState(null);
  const [editContent, setEditContent] = useState('');

  const fetchFeed = () => {
    fetch(`http://localhost:8080/feed/all`)
      .then(res => res.json())
      .then(data => {
        if (Array.isArray(data)) {
          setFeedItems(data);
        } else {
          setFeedItems([]);
        }
      })
      .catch(err => {
        console.error("Akış çekme hatası:", err);
        setFeedItems([]);
      });
  };

  useEffect(() => {
    if (currentUser) {
      fetchFeed();
    }
  }, [currentUser]);

  const handleRegister = (e) => {
    e.preventDefault();
    fetch('http://localhost:8080/register', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, email, password })
    })
      .then(async res => {
        if (res.ok) {
          alert("Kayıt başarılı! Şimdi giriş yapabilirsiniz.");
          setIsRegistering(false);
        } else {
          const errText = await res.text();
          alert("Kayıt başarısız: " + (errText || "Bilinmeyen hata"));
        }
      })
      .catch(err => console.error("Kayıt hatası:", err));
  };

 const handleLogin = (e) => {
    e.preventDefault();
    fetch('http://localhost:8080/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email, password })
    })
      .then(async res => {
        const text = await res.text();
        if (!res.ok) {
          throw new Error(text || "Giriş başarısız");
        }
        try {
          return text ? JSON.parse(text) : {};
        } catch (err) {
          // Eğer dönen cevap düz metin/ID ise objeye çevir
          return { id: Number(text), username: email.split('@')[0] };
        }
      })
      .then(data => {
        if (data && (data.id || data.username)) {
          setCurrentUser(data);
          localStorage.setItem('currentUser', JSON.stringify(data));
          fetchFeed();
        } else {
          alert("Giriş başarısız: Kullanıcı bilgileri alınamadı.");
        }
      })
      .catch(err => {
        console.error("Giriş hatası:", err);
        alert("Giriş başarısız: " + err.message);
      });
  };
  const handleLogout = () => {
    setCurrentUser(null);
    localStorage.removeItem('currentUser');
  };

  const handleTweetSubmit = (e) => {
    e.preventDefault();
    if (!content.trim() || !currentUser) return;

    fetch(`http://localhost:8080/tweet?userId=${currentUser.id}`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ content })
    })
      .then(res => {
        if (res.ok) {
          setContent('');
          fetchFeed();
        }
      })
      .catch(err => console.error("Tweet atma hatası:", err));
  };

  const handleDeleteTweet = (tweetId) => {
    if (!window.confirm("Bu tweeti silmek istediğine emin misin?")) return;

    fetch(`http://localhost:8080/tweet/${tweetId}?userId=${currentUser.id}`, {
      method: 'DELETE'
    })
      .then(res => {
        if (res.ok) {
          fetchFeed();
        } else {
          alert("Tweet silinemedi!");
        }
      })
      .catch(err => console.error("Tweet silme hatası:", err));
  };

  const handleUpdateTweet = (tweetId) => {
    if (!editContent.trim()) return;

    fetch(`http://localhost:8080/tweet/${tweetId}?userId=${currentUser.id}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ content: editContent })
    })
      .then(res => {
        if (res.ok) {
          setEditingTweetId(null);
          setEditContent('');
          fetchFeed();
        } else {
          alert("Tweet güncellenemedi!");
        }
      })
      .catch(err => console.error("Tweet güncelleme hatası:", err));
  };

  const handleLikeToggle = (item, likes) => {
    if (!currentUser) return;

    const userLiked = likes && likes.some(l => l.user && l.user.id === currentUser.id);
    const endpoint = userLiked ? 'dislike' : 'like';

    const url = userLiked 
      ? `http://localhost:8080/${endpoint}?userId=${currentUser.id}&tweetId=${item.id}`
      : `http://localhost:8080/${endpoint}?userId=${currentUser.id}&tweetId=${item.id}&isRetweet=${item.retweet}`;

    fetch(url, { method: 'POST' })
      .then(res => {
        if (res.ok) {
          fetchFeed();
        } else {
          res.text().then(err => alert(err));
        }
      })
      .catch(err => console.error("Beğeni/Dislike hatası:", err));
  };

  const handleRetweet = (tweetId) => {
    if (!currentUser) return;

    fetch(`http://localhost:8080/retweet?userId=${currentUser.id}&tweetId=${tweetId}`, {
      method: 'POST'
    })
      .then(async res => {
        if (res.ok) {
          fetchFeed();
        } else {
          const errorMessage = await res.text();
          alert(errorMessage || "Retweet yapılırken bir hata oluştu.");
        }
      })
      .catch(err => console.error("Retweet hatası:", err));
  };

  const handleCommentSubmit = (item, e) => {
    e.preventDefault();
    const commentText = commentContents[item.id];
    if (!commentText || !commentText.trim() || !currentUser) return;

    fetch(`http://localhost:8080/comment?userId=${currentUser.id}&tweetId=${item.id}&isRetweet=${item.retweet}`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ content: commentText })
    })
      .then(res => {
        if (res.ok) {
          setCommentContents({ ...commentContents, [item.id]: '' });
          fetchFeed();
        } else {
          alert("Yorum yapılırken bir hata oluştu.");
        }
      })
      .catch(err => console.error("Yorum hatası:", err));
  };

  const handleDeleteComment = (commentId) => {
    if (!window.confirm("Bu yorumu silmek istediğine emin misin?")) return;

    fetch(`http://localhost:8080/comment/${commentId}?userId=${currentUser.id}`, {
      method: 'DELETE'
    })
      .then(res => {
        if (res.ok) {
          fetchFeed();
        } else {
          res.text().then(err => alert(err));
        }
      })
      .catch(err => console.error("Yorum silme hatası:", err));
  };

  if (!currentUser) {
    return (
      <div style={{ maxWidth: '400px', margin: '80px auto', fontFamily: 'Arial', padding: '30px', border: '1px solid #ccd6dd', borderRadius: '15px', backgroundColor: '#f5f8fa' }}>
        <h2 style={{ color: '#1da1f2', textAlign: 'center' }}>{isRegistering ? 'X - Kayıt Ol' : 'X - Giriş Yap'}</h2>
        
        <form onSubmit={isRegistering ? handleRegister : handleLogin} style={{ display: 'flex', flexDirection: 'column', gap: '15px' }}>
          {isRegistering && (
            <input
              type="text"
              placeholder="Kullanıcı Adı"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              style={{ padding: '10px', borderRadius: '8px', border: '1px solid #ccd6dd' }}
              required
            />
          )}
          <input
            type="email"
            placeholder="E-posta Adresi"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            style={{ padding: '10px', borderRadius: '8px', border: '1px solid #ccd6dd' }}
            required
          />
          <input
            type="password"
            placeholder="Şifre"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            style={{ padding: '10px', borderRadius: '8px', border: '1px solid #ccd6dd' }}
            required
          />
          <button
            type="submit"
            style={{ backgroundColor: '#1da1f2', color: 'white', border: 'none', padding: '10px', borderRadius: '20px', fontWeight: 'bold', cursor: 'pointer' }}
          >
            {isRegistering ? 'Kayıt Ol' : 'Giriş Yap'}
          </button>
        </form>

        <p style={{ textAlign: 'center', marginTop: '15px', fontSize: '14px', color: '#657786' }}>
          {isRegistering ? 'Zaten hesabın var mı?' : 'Hesabın yok mu?'}
          <span
            onClick={() => setIsRegistering(!isRegistering)}
            style={{ color: '#1da1f2', cursor: 'pointer', fontWeight: 'bold', marginLeft: '5px' }}
          >
            {isRegistering ? 'Giriş Yap' : 'Kayıt Ol'}
          </span>
        </p>
      </div>
    );
  }

  return (
    <div style={{ maxWidth: '600px', margin: '40px auto', fontFamily: 'Arial, sans-serif', padding: '20px', border: '1px solid #e1e8ed', borderRadius: '15px' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <h2 style={{ color: '#1da1f2', margin: 0 }}>X (Twitter) Clone</h2>
        <button
          onClick={handleLogout}
          style={{ backgroundColor: '#e0245e', color: 'white', border: 'none', padding: '5px 10px', borderRadius: '10px', cursor: 'pointer' }}
        >
          Çıkış Yap
        </button>
      </div>

      <p style={{ color: '#657786', fontSize: '14px' }}>Hoş geldin, <b>{currentUser.username}</b>!</p>

      {/* Tweet Atma Formu */}
      <form onSubmit={handleTweetSubmit} style={{ marginBottom: '20px', display: 'flex', flexDirection: 'column' }}>
        <textarea
          rows="3"
          placeholder="Neler oluyor?"
          value={content}
          onChange={(e) => setContent(e.target.value)}
          maxLength="280"
          style={{ padding: '10px', borderRadius: '8px', border: '1px solid #ccd6dd', resize: 'none', marginBottom: '10px', fontSize: '16px' }}
        />
        <button
          type="submit"
          style={{ alignSelf: 'flex-end', backgroundColor: '#1da1f2', color: 'white', border: 'none', padding: '10px 20px', borderRadius: '20px', fontWeight: 'bold', cursor: 'pointer' }}
        >
          Tweetle
        </button>
      </form>

      <hr style={{ border: '0.5px solid #e1e8ed' }} />

      <h3>Genel Akış</h3>
      {feedItems.length === 0 ? (
        <p style={{ color: '#657786', textAlign: 'center' }}>Henüz gönderi yok. İlk gönderiyi sen at!</p>
      ) : (
        <ul style={{ listStyle: 'none', padding: 0 }}>
          {feedItems.map(item => {
            const isOwner = item.tweetOwner && item.tweetOwner.id === currentUser.id;
            const userLiked = item.likes && item.likes.some(l => l.user && l.user.id === currentUser.id);

            return (
              <li key={item.id} style={{ padding: '15px', borderBottom: '1px solid #e1e8ed', backgroundColor: '#f5f8fa', borderRadius: '10px', marginBottom: '15px' }}>
                
                {/* Retweet Bilgisi */}
                {item.retweet && (
                  <div style={{ fontSize: '12px', color: '#17bf63', fontWeight: 'bold', marginBottom: '5px' }}>
                    🔄 @{item.retweeterUser?.username} retweetledi
                  </div>
                )}

                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '5px' }}>
                  <span style={{ fontWeight: 'bold', color: '#14171a' }}>@{item.tweetOwner?.username}</span>

                  {isOwner && !item.retweet && (
                    <div style={{ display: 'flex', gap: '10px' }}>
                      <button
                        onClick={() => { setEditingTweetId(item.id); setEditContent(item.content); }}
                        style={{ backgroundColor: 'transparent', border: 'none', color: '#1da1f2', cursor: 'pointer', fontSize: '12px', fontWeight: 'bold' }}
                      >
                        ✏️ Düzenle
                      </button>
                      <button
                        onClick={() => handleDeleteTweet(item.id)}
                        style={{ backgroundColor: 'transparent', border: 'none', color: '#e0245e', cursor: 'pointer', fontSize: '12px', fontWeight: 'bold' }}
                      >
                        🗑️ Sil
                      </button>
                    </div>
                  )}
                </div>

                {/* Düzenleme Modu */}
                {editingTweetId === item.id ? (
                  <div style={{ marginBottom: '10px' }}>
                    <textarea
                      value={editContent}
                      onChange={(e) => setEditContent(e.target.value)}
                      style={{ width: '100%', padding: '8px', borderRadius: '6px', border: '1px solid #ccd6dd' }}
                    />
                    <div style={{ display: 'flex', gap: '5px', marginTop: '5px' }}>
                      <button onClick={() => handleUpdateTweet(item.id)} style={{ backgroundColor: '#17bf63', color: 'white', border: 'none', padding: '5px 10px', borderRadius: '5px', cursor: 'pointer' }}>Kaydet</button>
                      <button onClick={() => setEditingTweetId(null)} style={{ backgroundColor: '#657786', color: 'white', border: 'none', padding: '5px 10px', borderRadius: '5px', cursor: 'pointer' }}>İptal</button>
                    </div>
                  </div>
                ) : (
                  <p style={{ margin: '0 0 10px 0', fontSize: '15px', color: '#14171a' }}>{item.content}</p>
                )}
                
                <div style={{ display: 'flex', alignItems: 'center', gap: '15px', marginBottom: '10px' }}>
                  <button
                    onClick={() => handleLikeToggle(item, item.likes)}
                    style={{ backgroundColor: 'transparent', border: 'none', color: userLiked ? '#e0245e' : '#657786', cursor: 'pointer', fontWeight: 'bold', padding: 0 }}
                  >
                    {userLiked ? '❤️ Beğenildi' : '🤍 Beğen'} ({item.likes ? item.likes.length : 0})
                  </button>

                  <button
                    onClick={() => handleRetweet(item.id)}
                    style={{ backgroundColor: 'transparent', border: 'none', color: '#17bf63', cursor: 'pointer', fontWeight: 'bold', padding: 0 }}
                  >
                    🔁 Retweet
                  </button>

                  <small style={{ color: '#657786', marginLeft: 'auto' }}>{new Date(item.createdAt).toLocaleString()}</small>
                </div>

                {/* Yorumlar Listesi */}
                {item.comments && item.comments.length > 0 && (
                  <div style={{ marginTop: '10px', paddingLeft: '10px', borderLeft: '2px solid #ccd6dd' }}>
                    {item.comments.map(comment => {
                      const canDeleteComment = comment.user?.id === currentUser.id || isOwner;
                      return (
                        <div key={comment.id} style={{ fontSize: '13px', marginBottom: '5px', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                          <div>
                            <b>@{comment.user?.username || 'Kullanıcı'}:</b> {comment.content}
                          </div>
                          {canDeleteComment && (
                            <button
                              onClick={() => handleDeleteComment(comment.id)}
                              style={{ backgroundColor: 'transparent', border: 'none', color: '#e0245e', cursor: 'pointer', fontSize: '11px' }}
                            >
                              Sil
                            </button>
                          )}
                        </div>
                      );
                    })}
                  </div>
                )}

                {/* Yorum Yapma Formu */}
                <form onSubmit={(e) => handleCommentSubmit(item, e)} style={{ display: 'flex', marginTop: '10px', gap: '5px' }}>
                  <input
                    type="text"
                    placeholder="Yanıtla..."
                    value={commentContents[item.id] || ''}
                    onChange={(e) => setCommentContents({ ...commentContents, [item.id]: e.target.value })}
                    style={{ flex: 1, padding: '5px 10px', borderRadius: '6px', border: '1px solid #ccd6dd', fontSize: '13px' }}
                  />
                  <button
                    type="submit"
                    style={{ backgroundColor: '#1da1f2', color: 'white', border: 'none', padding: '5px 10px', borderRadius: '6px', cursor: 'pointer', fontSize: '12px' }}
                  >
                    Yanıtla
                  </button>
                </form>
              </li>
            );
          })}
        </ul>
      )}
    </div>
  );
}

export default App;