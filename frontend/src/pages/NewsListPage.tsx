import { useEffect, useState } from 'react';
import {
    Container, Row, Col, Form, InputGroup,
    Button, Spinner, Alert, Pagination
} from 'react-bootstrap';
import { getNewsByPage, searchNews, getNewsByCategory } from '../api/newsApi';
import { getAllCategories } from '../api/categoryApi';
import type {News, Category, PageResponse} from '../types';
import NewsCard from '../components/NewsCard';

const NewsListPage = () => {
    const [newsPage, setNewsPage]       = useState<PageResponse<News> | null>(null);
    const [news, setNews]               = useState<News[]>([]);
    const [categories, setCategories]   = useState<Category[]>([]);
    const [searchQuery, setSearchQuery] = useState('');
    const [searchInput, setSearchInput] = useState('');
    const [selectedCategory, setSelectedCategory] = useState<number | null>(null);
    const [currentPage, setCurrentPage] = useState(1);
    const [loading, setLoading]         = useState(true);
    const [error, setError]             = useState('');

    // isMode: '' = paginacija, 'search' = pretraga, 'category' = po kategoriji
    const [mode, setMode] = useState<'' | 'search' | 'category'>('');

    useEffect(() => {
        getAllCategories()
            .then(setCategories)
            .catch(() => {});
    }, []);

    useEffect(() => {
        const fetchNews = async () => {
            setLoading(true);
            setError('');
            try {
                if (mode === 'search' && searchQuery) {
                    const results = await searchNews(searchQuery);
                    setNews(results);
                    setNewsPage(null);
                } else if (mode === 'category' && selectedCategory !== null) {
                    const results = await getNewsByCategory(selectedCategory);
                    setNews(results);
                    setNewsPage(null);
                } else {
                    const page = await getNewsByPage(currentPage);
                    setNewsPage(page);
                    setNews(page.data);
                }
            } catch {
                setError('Greška prilikom učitavanja vesti.');
            } finally {
                setLoading(false);
            }
        };
        fetchNews();
    }, [mode, searchQuery, selectedCategory, currentPage]);

    const handleSearch = (e: React.FormEvent) => {
        e.preventDefault();
        setSelectedCategory(null);
        setCurrentPage(1);
        setSearchQuery(searchInput);
        setMode('search');
    };

    const handleCategoryClick = (id: number) => {
        setSearchInput('');
        setSearchQuery('');
        setCurrentPage(1);
        setSelectedCategory(id);
        setMode('category');
    };

    const handleReset = () => {
        setSearchInput('');
        setSearchQuery('');
        setSelectedCategory(null);
        setCurrentPage(1);
        setMode('');
    };

    const renderPagination = () => {
        if (!newsPage || newsPage.totalPages <= 1) return null;
        const items = [];
        for (let i = 1; i <= newsPage.totalPages; i++) {
            items.push(
                <Pagination.Item
                    key={i}
                    active={i === currentPage}
                    onClick={() => setCurrentPage(i)}
                >
                    {i}
                </Pagination.Item>
            );
        }
        return <Pagination className="justify-content-center mt-4">{items}</Pagination>;
    };

    return (
        <Container className="mt-4">
            <h2 className="mb-4 border-bottom pb-2">Sve vesti</h2>

            {/* Pretraga */}
            <Form onSubmit={handleSearch} className="mb-3">
                <InputGroup>
                    <Form.Control
                        type="text"
                        placeholder="Pretraži vesti..."
                        value={searchInput}
                        onChange={(e) => setSearchInput(e.target.value)}
                    />
                    <Button type="submit" variant="primary">Traži</Button>
                    {mode !== '' && (
                        <Button variant="outline-secondary" onClick={handleReset}>Resetuj</Button>
                    )}
                </InputGroup>
            </Form>

            {/* Kategorije */}
            <div className="mb-4 d-flex flex-wrap gap-2">
                {categories.map((cat) => (
                    <Button
                        key={cat.id}
                        size="sm"
                        variant={selectedCategory === cat.id ? 'primary' : 'outline-primary'}
                        onClick={() => handleCategoryClick(cat.id)}
                    >
                        {cat.name}
                    </Button>
                ))}
            </div>

            {/* Status */}
            {mode === 'search' && searchQuery && (
                <p className="text-muted mb-3">Rezultati pretrage za: <strong>{searchQuery}</strong></p>
            )}
            {mode === 'category' && (
                <p className="text-muted mb-3">
                    Kategorija: <strong>{categories.find(c => c.id === selectedCategory)?.name}</strong>
                </p>
            )}

            {/* Vesti */}
            {loading ? (
                <div className="d-flex justify-content-center mt-5">
                    <Spinner animation="border" />
                </div>
            ) : error ? (
                <Alert variant="danger">{error}</Alert>
            ) : news.length === 0 ? (
                <Alert variant="info">Nema pronađenih vesti.</Alert>
            ) : (
                <Row xs={1} sm={2} lg={3} className="g-4">
                    {news.map((n) => (
                        <Col key={n.id}>
                            <NewsCard news={n} />
                        </Col>
                    ))}
                </Row>
            )}

            {renderPagination()}
        </Container>
    );
};

export default NewsListPage;